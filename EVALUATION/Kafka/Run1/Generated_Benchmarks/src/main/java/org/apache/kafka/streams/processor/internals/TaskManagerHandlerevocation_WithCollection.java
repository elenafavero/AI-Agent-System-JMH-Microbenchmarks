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
public class TaskManagerHandlerevocation_WithCollection {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public java.util.Collection<org.apache.kafka.common.TopicPartition> revokedPartitions;
        public BenchmarkTaskManager taskManager;
        public int generation;

        @Setup(Level.Iteration)
        public void setup() {
            generation++;

            final java.util.List<org.apache.kafka.common.TopicPartition> partitions = new java.util.ArrayList<>(itemCount);
            final java.util.List<BenchmarkTask> activeTasks = new java.util.ArrayList<>(itemCount);
            final java.util.Set<org.apache.kafka.common.TopicPartition> revokedSet = new java.util.LinkedHashSet<>(itemCount);

            for (int i = 0; i < itemCount; i++) {
                final org.apache.kafka.common.TopicPartition topicPartition =
                    new org.apache.kafka.common.TopicPartition("benchmark-topic-" + (i % 4), generation * 10000 + i);
                partitions.add(topicPartition);
                revokedSet.add(topicPartition);

                final java.util.Set<org.apache.kafka.common.TopicPartition> inputPartitions =
                    java.util.Collections.singleton(topicPartition);

                activeTasks.add(
                    new BenchmarkTask(
                        new org.apache.kafka.streams.processor.TaskId(generation, i),
                        inputPartitions,
                        (i & 1) == 0,
                        generation + i
                    )
                );
            }

            revokedPartitions = partitions;
            taskManager = new BenchmarkTaskManager(activeTasks);
        }
    }

    @Benchmark
    public void benchmarkHandleRevocation(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.revokedPartitions);
        blackhole.consume(state.taskManager);

        state.taskManager.handleRevocation(state.revokedPartitions);

        blackhole.consume(state.taskManager.lockedTaskCount);
        blackhole.consume(state.taskManager.lastRevokedTaskCount);
        blackhole.consume(state.taskManager.lastCommitNeededTaskCount);
        blackhole.consume(state.taskManager.lastCommitMapSize);
        blackhole.consume(state.taskManager.commitInvocationCount);
        blackhole.consume(state.taskManager.postCommitInvocationCount);
        blackhole.consume(state.taskManager.suspendInvocationCount);
        blackhole.consume(state.taskManager.revokedPartitionChecksum);
        blackhole.consume(state.taskManager.postCommitChecksum);
        blackhole.consume(state.taskManager.suspendChecksum);
    }

    static final class BenchmarkTaskManager {
        private final java.util.List<BenchmarkTask> activeRunningTasks;

        int lockedTaskCount;
        int lastRevokedTaskCount;
        int lastCommitNeededTaskCount;
        int lastCommitMapSize;
        int commitInvocationCount;
        int postCommitInvocationCount;
        int suspendInvocationCount;
        long revokedPartitionChecksum;
        long postCommitChecksum;
        long suspendChecksum;

        BenchmarkTaskManager(final java.util.List<BenchmarkTask> activeRunningTasks) {
            this.activeRunningTasks = activeRunningTasks;
        }

        void handleRevocation(final java.util.Collection<org.apache.kafka.common.TopicPartition> revokedPartitions) {
            final java.util.Set<org.apache.kafka.common.TopicPartition> remainingRevokedPartitions =
                new java.util.HashSet<>(revokedPartitions);

            final java.util.Set<BenchmarkTask> revokedActiveTasks = new java.util.HashSet<>();
            final java.util.Set<BenchmarkTask> commitNeededActiveTasks = new java.util.HashSet<>();
            final java.util.Map<BenchmarkTask, java.util.Map<org.apache.kafka.common.TopicPartition, org.apache.kafka.clients.consumer.OffsetAndMetadata>> consumedOffsetsPerTask =
                new java.util.HashMap<>();

            final java.util.Set<org.apache.kafka.streams.processor.TaskId> lockedTaskIds = new java.util.HashSet<>();
            for (final BenchmarkTask task : activeRunningTaskIterable()) {
                lockedTaskIds.add(task.id());
            }
            maybeLockTasks(lockedTaskIds);

            boolean revokedTasksNeedCommit = false;
            for (final BenchmarkTask task : activeRunningTaskIterable()) {
                if (remainingRevokedPartitions.containsAll(task.inputPartitions())) {
                    revokedActiveTasks.add(task);
                    remainingRevokedPartitions.removeAll(task.inputPartitions());
                    revokedTasksNeedCommit |= task.commitNeeded();
                } else if (task.commitNeeded()) {
                    commitNeededActiveTasks.add(task);
                }
            }

            revokeTasksInStateUpdater(remainingRevokedPartitions);

            if (revokedTasksNeedCommit) {
                prepareCommitAndAddOffsetsToMap(revokedActiveTasks, consumedOffsetsPerTask);
                prepareCommitAndAddOffsetsToMap(commitNeededActiveTasks, consumedOffsetsPerTask);
                commitOffsetsOrTransaction(consumedOffsetsPerTask);
            }

            for (final BenchmarkTask task : revokedActiveTasks) {
                task.postCommit(true);
                postCommitInvocationCount++;
                postCommitChecksum += task.postCommitChecksum;
            }

            if (revokedTasksNeedCommit) {
                for (final BenchmarkTask task : commitNeededActiveTasks) {
                    task.postCommit(false);
                    postCommitInvocationCount++;
                    postCommitChecksum += task.postCommitChecksum;
                }
            }

            for (final BenchmarkTask task : revokedActiveTasks) {
                task.suspend();
                suspendInvocationCount++;
                suspendChecksum += task.suspendChecksum;
            }

            maybeUnlockTasks(lockedTaskIds);

            lastRevokedTaskCount = revokedActiveTasks.size();
            lastCommitNeededTaskCount = commitNeededActiveTasks.size();
            lastCommitMapSize = consumedOffsetsPerTask.size();
        }

        java.lang.Iterable<BenchmarkTask> activeRunningTaskIterable() {
            return activeRunningTasks;
        }

        void maybeLockTasks(final java.util.Set<org.apache.kafka.streams.processor.TaskId> lockedTaskIds) {
            lockedTaskCount = lockedTaskIds.size();
            revokedPartitionChecksum += lockedTaskCount;
        }

        void maybeUnlockTasks(final java.util.Set<org.apache.kafka.streams.processor.TaskId> lockedTaskIds) {
            revokedPartitionChecksum += lockedTaskIds.size();
        }

        void revokeTasksInStateUpdater(final java.util.Set<org.apache.kafka.common.TopicPartition> remainingRevokedPartitions) {
            long checksum = 0L;
            for (final org.apache.kafka.common.TopicPartition topicPartition : remainingRevokedPartitions) {
                checksum += topicPartition.partition();
                checksum += topicPartition.topic().length();
            }
            revokedPartitionChecksum += checksum;
        }

        void prepareCommitAndAddOffsetsToMap(
            final java.util.Set<BenchmarkTask> tasks,
            final java.util.Map<BenchmarkTask, java.util.Map<org.apache.kafka.common.TopicPartition, org.apache.kafka.clients.consumer.OffsetAndMetadata>> consumedOffsetsPerTask
        ) {
            for (final BenchmarkTask task : tasks) {
                final java.util.Map<org.apache.kafka.common.TopicPartition, org.apache.kafka.clients.consumer.OffsetAndMetadata> offsets =
                    new java.util.HashMap<>();
                for (final org.apache.kafka.common.TopicPartition topicPartition : task.inputPartitions()) {
                    offsets.put(topicPartition, new org.apache.kafka.clients.consumer.OffsetAndMetadata(task.offsetFor(topicPartition)));
                    revokedPartitionChecksum += topicPartition.partition();
                }
                consumedOffsetsPerTask.put(task, offsets);
            }
        }

        void commitOffsetsOrTransaction(
            final java.util.Map<BenchmarkTask, java.util.Map<org.apache.kafka.common.TopicPartition, org.apache.kafka.clients.consumer.OffsetAndMetadata>> consumedOffsetsPerTask
        ) {
            commitInvocationCount++;
            long checksum = 0L;
            for (final java.util.Map.Entry<BenchmarkTask, java.util.Map<org.apache.kafka.common.TopicPartition, org.apache.kafka.clients.consumer.OffsetAndMetadata>> entry : consumedOffsetsPerTask.entrySet()) {
                checksum += entry.getKey().id().partition();
                for (final java.util.Map.Entry<org.apache.kafka.common.TopicPartition, org.apache.kafka.clients.consumer.OffsetAndMetadata> offsetEntry : entry.getValue().entrySet()) {
                    checksum += offsetEntry.getKey().partition();
                    checksum += offsetEntry.getValue().offset();
                }
            }
            revokedPartitionChecksum += checksum;
        }
    }

    static final class BenchmarkTask {
        private final org.apache.kafka.streams.processor.TaskId id;
        private final java.util.Set<org.apache.kafka.common.TopicPartition> inputPartitions;
        private final boolean commitNeeded;
        private final long baseOffset;

        long postCommitChecksum;
        long suspendChecksum;

        BenchmarkTask(
            final org.apache.kafka.streams.processor.TaskId id,
            final java.util.Set<org.apache.kafka.common.TopicPartition> inputPartitions,
            final boolean commitNeeded,
            final long baseOffset
        ) {
            this.id = id;
            this.inputPartitions = inputPartitions;
            this.commitNeeded = commitNeeded;
            this.baseOffset = baseOffset;
        }

        org.apache.kafka.streams.processor.TaskId id() {
            return id;
        }

        java.util.Set<org.apache.kafka.common.TopicPartition> inputPartitions() {
            return inputPartitions;
        }

        boolean commitNeeded() {
            return commitNeeded;
        }

        long offsetFor(final org.apache.kafka.common.TopicPartition topicPartition) {
            return baseOffset + topicPartition.partition();
        }

        void postCommit(final boolean enforceCheckpoint) {
            long checksum = enforceCheckpoint ? 1L : 0L;
            checksum += id.subtopology();
            checksum += id.partition();
            for (final org.apache.kafka.common.TopicPartition topicPartition : inputPartitions) {
                checksum += topicPartition.partition();
                checksum += topicPartition.topic().length();
            }
            postCommitChecksum = checksum;
        }

        void suspend() {
            long checksum = id.subtopology() + id.partition();
            for (final org.apache.kafka.common.TopicPartition topicPartition : inputPartitions) {
                checksum += topicPartition.partition() * 31L;
            }
            suspendChecksum = checksum;
        }
    }
}