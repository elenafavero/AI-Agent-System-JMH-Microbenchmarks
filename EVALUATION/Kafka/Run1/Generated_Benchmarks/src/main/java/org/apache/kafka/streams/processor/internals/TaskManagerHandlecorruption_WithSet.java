package org.apache.kafka.streams.processor.internals;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class TaskManagerHandlecorruption_WithSet {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int corruptedTaskCount;

        public java.util.Set<org.apache.kafka.streams.processor.TaskId> corruptedTasks;
        public BenchmarkTaskManager taskManager;
        public int topologyEpoch;

        @Setup(Level.Iteration)
        public void setup() {
            topologyEpoch++;
            corruptedTasks = new java.util.LinkedHashSet<>();
            final java.util.Set<org.apache.kafka.streams.processor.TaskId> allTaskIds = new java.util.LinkedHashSet<>();
            for (int i = 0; i < corruptedTaskCount; i++) {
                final org.apache.kafka.streams.processor.TaskId taskId =
                    new org.apache.kafka.streams.processor.TaskId(topologyEpoch, i);
                corruptedTasks.add(taskId);
                allTaskIds.add(taskId);
            }
            for (int i = 0; i < corruptedTaskCount; i++) {
                allTaskIds.add(new org.apache.kafka.streams.processor.TaskId(topologyEpoch + 1, i));
            }
            taskManager = new BenchmarkTaskManager(allTaskIds);
        }
    }

    @Benchmark
    public void handleCorruption(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.corruptedTasks);
        final boolean result = state.taskManager.handleCorruption(state.corruptedTasks);
        blackhole.consume(result);
        blackhole.consume(state.taskManager.lockedTaskCount);
        blackhole.consume(state.taskManager.lastCommittedTaskCount);
        blackhole.consume(state.taskManager.lastClosedDirtyTaskCount);
        blackhole.consume(state.taskManager.commitInvocationCount);
        blackhole.consume(state.taskManager.closeInvocationCount);
    }

    static final class BenchmarkTaskManager {
        private final java.util.Map<org.apache.kafka.streams.processor.TaskId, BenchmarkTask> tasksById;
        int lockedTaskCount;
        int lastCommittedTaskCount;
        int lastClosedDirtyTaskCount;
        int commitInvocationCount;
        int closeInvocationCount;

        BenchmarkTaskManager(final java.util.Set<org.apache.kafka.streams.processor.TaskId> taskIds) {
            this.tasksById = new java.util.LinkedHashMap<>();
            int index = 0;
            for (final org.apache.kafka.streams.processor.TaskId taskId : taskIds) {
                tasksById.put(taskId, new BenchmarkTask(taskId, (index++ & 1) == 0));
            }
        }

        boolean handleCorruption(final java.util.Set<org.apache.kafka.streams.processor.TaskId> corruptedTasks) {
            final java.util.Set<org.apache.kafka.streams.processor.TaskId> activeTasks = new java.util.HashSet<>(activeTaskIds());

            maybeLockTasks(activeTasks);

            final java.util.Set<BenchmarkTask> corruptedActiveTasks = new java.util.HashSet<>();
            final java.util.Set<BenchmarkTask> corruptedStandbyTasks = new java.util.HashSet<>();

            for (final org.apache.kafka.streams.processor.TaskId taskId : corruptedTasks) {
                final BenchmarkTask task = task(taskId);
                if (task.isActive()) {
                    corruptedActiveTasks.add(task);
                } else {
                    corruptedStandbyTasks.add(task);
                }
            }

            closeDirtyAndRevive(corruptedStandbyTasks, true);

            final java.util.Collection<BenchmarkTask> tasksToCommit = new java.util.HashSet<>();
            for (final BenchmarkTask task : allTasksPerId().values()) {
                if (task.state() == BenchmarkTaskState.RUNNING && !corruptedTasks.contains(task.id())) {
                    tasksToCommit.add(task);
                }
            }
            commitTasksAndMaybeUpdateCommittableOffsets(tasksToCommit, new java.util.HashMap<org.apache.kafka.streams.processor.TaskId, java.lang.Long>());

            closeDirtyAndRevive(corruptedActiveTasks, true);

            maybeUnlockTasks(activeTasks);

            return !corruptedActiveTasks.isEmpty();
        }

        java.util.Set<org.apache.kafka.streams.processor.TaskId> activeTaskIds() {
            final java.util.Set<org.apache.kafka.streams.processor.TaskId> activeTaskIds = new java.util.HashSet<>();
            for (final BenchmarkTask task : tasksById.values()) {
                if (task.isActive()) {
                    activeTaskIds.add(task.id());
                }
            }
            return activeTaskIds;
        }

        BenchmarkTask task(final org.apache.kafka.streams.processor.TaskId taskId) {
            return tasksById.get(taskId);
        }

        java.util.Map<org.apache.kafka.streams.processor.TaskId, BenchmarkTask> allTasksPerId() {
            return tasksById;
        }

        void maybeLockTasks(final java.util.Set<org.apache.kafka.streams.processor.TaskId> activeTasks) {
            lockedTaskCount = activeTasks.size();
        }

        void maybeUnlockTasks(final java.util.Set<org.apache.kafka.streams.processor.TaskId> activeTasks) {
            lockedTaskCount -= activeTasks.size();
        }

        void closeDirtyAndRevive(final java.util.Collection<BenchmarkTask> tasks, final boolean markCorrupted) {
            closeInvocationCount++;
            int processed = 0;
            for (final BenchmarkTask task : tasks) {
                task.markDirty(markCorrupted);
                task.revive();
                processed++;
            }
            lastClosedDirtyTaskCount = processed;
        }

        void commitTasksAndMaybeUpdateCommittableOffsets(
            final java.util.Collection<BenchmarkTask> tasks,
            final java.util.Map<org.apache.kafka.streams.processor.TaskId, java.lang.Long> offsets
        ) {
            commitInvocationCount++;
            int committed = 0;
            long offset = 0L;
            for (final BenchmarkTask task : tasks) {
                task.commit();
                offsets.put(task.id(), offset++);
                committed++;
            }
            lastCommittedTaskCount = committed;
        }
    }

    enum BenchmarkTaskState {
        RUNNING,
        DIRTY_CLOSED
    }

    static final class BenchmarkTask {
        private final org.apache.kafka.streams.processor.TaskId id;
        private final boolean active;
        private BenchmarkTaskState state;
        private boolean corrupted;

        BenchmarkTask(final org.apache.kafka.streams.processor.TaskId id, final boolean active) {
            this.id = id;
            this.active = active;
            this.state = BenchmarkTaskState.RUNNING;
        }

        org.apache.kafka.streams.processor.TaskId id() {
            return id;
        }

        boolean isActive() {
            return active;
        }

        BenchmarkTaskState state() {
            return state;
        }

        void commit() {
            corrupted = false;
        }

        void markDirty(final boolean markCorrupted) {
            corrupted = markCorrupted;
            state = BenchmarkTaskState.DIRTY_CLOSED;
        }

        void revive() {
            if (corrupted || state == BenchmarkTaskState.DIRTY_CLOSED) {
                state = BenchmarkTaskState.RUNNING;
            }
        }
    }
}