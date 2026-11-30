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
public class KafkaConsumerResume_WithCollection {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int partitionCount;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public java.util.Collection<org.apache.kafka.common.TopicPartition> partitions;
        public java.util.Set<org.apache.kafka.common.TopicPartition> pausedPartitionsView;

        @Setup(Level.Trial)
        public void setup() {
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST);
            java.util.List<org.apache.kafka.common.TopicPartition> assignedPartitions =
                new java.util.ArrayList<>(partitionCount);
            java.util.List<org.apache.kafka.common.TopicPartition> benchmarkPartitions =
                new java.util.ArrayList<>(partitionCount);
            for (int i = 0; i < partitionCount; i++) {
                org.apache.kafka.common.TopicPartition topicPartition =
                    new org.apache.kafka.common.TopicPartition("benchmark-topic-" + (i % 4), i);
                assignedPartitions.add(topicPartition);
                benchmarkPartitions.add(topicPartition);
            }
            consumer.assign(assignedPartitions);
            partitions = benchmarkPartitions;
            pausedPartitionsView = new java.util.HashSet<>(benchmarkPartitions);
        }

        @Setup(Level.Invocation)
        public void pauseBeforeInvocation() {
            consumer.pause(partitions);
        }
    }

    @Benchmark
    public void resume(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.consumer.resume(state.partitions);
        java.util.Set<org.apache.kafka.common.TopicPartition> pausedAfterResume = state.consumer.paused();
        blackhole.consume(pausedAfterResume);
        blackhole.consume(pausedAfterResume.size());
        blackhole.consume(pausedAfterResume.containsAll(state.pausedPartitionsView));
    }
}