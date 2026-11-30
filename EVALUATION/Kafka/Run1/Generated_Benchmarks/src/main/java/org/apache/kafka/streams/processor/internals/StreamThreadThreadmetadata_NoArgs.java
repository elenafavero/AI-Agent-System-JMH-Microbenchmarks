package org.apache.kafka.streams.processor.internals;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class StreamThreadThreadmetadata_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        org.apache.kafka.streams.processor.internals.StreamThread streamThread;
        org.apache.kafka.streams.ThreadMetadata threadMetadataValue;

        @Param({"10", "100"})
        int taskCount;

        @Setup
        public void setup() throws Exception {
            threadMetadataValue = new org.apache.kafka.streams.processor.internals.ThreadMetadataImpl(
                "thread-name-" + taskCount,
                "thread-state-" + taskCount,
                "main-consumer-client-id-" + taskCount,
                "restore-consumer-client-id-" + taskCount,
                "producer-client-id-" + taskCount,
                "admin-client-id-" + taskCount,
                createTaskMetadataSet(taskCount),
                createTaskMetadataSet(taskCount + 1)
            );

            java.lang.reflect.Field theUnsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            theUnsafeField.setAccessible(true);
            sun.misc.Unsafe unsafe = (sun.misc.Unsafe) theUnsafeField.get(null);
            streamThread = (org.apache.kafka.streams.processor.internals.StreamThread) unsafe.allocateInstance(org.apache.kafka.streams.processor.internals.StreamThread.class);

            java.lang.reflect.Field field = org.apache.kafka.streams.processor.internals.StreamThread.class.getDeclaredField("threadMetadata");
            field.setAccessible(true);
            field.set(streamThread, threadMetadataValue);
        }

        private static java.util.Set<org.apache.kafka.streams.TaskMetadata> createTaskMetadataSet(final int count) {
            final java.util.Set<org.apache.kafka.streams.TaskMetadata> tasks = new java.util.HashSet<>();
            for (int i = 0; i < count; i++) {
                final org.apache.kafka.common.TopicPartition topicPartition =
                    new org.apache.kafka.common.TopicPartition("topic-" + i, i);
                final java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> committedOffsets =
                    java.util.Collections.singletonMap(topicPartition, java.lang.Long.valueOf(i));
                final java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> endOffsets =
                    java.util.Collections.singletonMap(topicPartition, java.lang.Long.valueOf(i + 1L));
                tasks.add(new org.apache.kafka.streams.processor.internals.TaskMetadataImpl(
                    new org.apache.kafka.streams.processor.TaskId(0, i),
                    java.util.Collections.singleton(topicPartition),
                    committedOffsets,
                    endOffsets,
                    java.util.Optional.of(java.lang.Long.valueOf(i))
                ));
            }
            return tasks;
        }
    }

    @Benchmark
    public void threadMetadata(final BenchmarkState state, final org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.kafka.streams.processor.internals.StreamThread streamThread = state.streamThread;
        blackhole.consume(streamThread);
        org.apache.kafka.streams.ThreadMetadata result = streamThread.threadMetadata();
        blackhole.consume(result);
        blackhole.consume(result.threadName());
        blackhole.consume(result.threadState());
        blackhole.consume(result.consumerClientId());
        blackhole.consume(result.restoreConsumerClientId());
        blackhole.consume(result.producerClientIds());
        blackhole.consume(result.adminClientId());
        blackhole.consume(result.activeTasks());
        blackhole.consume(result.standbyTasks());
        blackhole.consume(state.threadMetadataValue);
        blackhole.consume(state.taskCount);
    }
}