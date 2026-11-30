package org.apache.kafka.clients.consumer;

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
public class MockConsumerCommitsync_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int partitionCount;

        @Param({"100", "1000"})
        public int offsetBase;

        public java.lang.String topic;
        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public java.util.List<org.apache.kafka.common.TopicPartition> assignedPartitions;
        public java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> beginningOffsets;

        @Setup(Level.Trial)
        public void setup() {
            topic = "benchmark-topic-" + partitionCount;
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(
                    org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST
            );

            assignedPartitions = new java.util.ArrayList<>(partitionCount);
            beginningOffsets = new java.util.HashMap<>(partitionCount);

            for (int i = 0; i < partitionCount; i++) {
                org.apache.kafka.common.TopicPartition topicPartition =
                        new org.apache.kafka.common.TopicPartition(topic, i);
                assignedPartitions.add(topicPartition);
                beginningOffsets.put(topicPartition, (long) offsetBase + i);
            }

            consumer.assign(assignedPartitions);
            consumer.updateBeginningOffsets(beginningOffsets);

            for (int i = 0; i < partitionCount; i++) {
                org.apache.kafka.common.TopicPartition topicPartition = assignedPartitions.get(i);
                consumer.seek(topicPartition, (long) offsetBase + i + 1L);
            }
        }

        @Setup(Level.Invocation)
        public void refreshPositions() {
            for (int i = 0; i < partitionCount; i++) {
                org.apache.kafka.common.TopicPartition topicPartition = assignedPartitions.get(i);
                consumer.seek(topicPartition, (long) offsetBase + i + 1L);
            }
        }
    }

    @Benchmark
    public void benchmarkCommitSync(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.consumer);
        blackhole.consume(state.assignedPartitions);
        state.consumer.commitSync();
        blackhole.consume(state.consumer.committed(new java.util.HashSet<>(state.assignedPartitions)));
    }
}