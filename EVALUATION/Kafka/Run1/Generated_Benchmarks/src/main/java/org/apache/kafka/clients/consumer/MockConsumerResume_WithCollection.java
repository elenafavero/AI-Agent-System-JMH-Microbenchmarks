package org.apache.kafka.clients.consumer;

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

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MockConsumerResume_WithCollection {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public java.util.Collection<org.apache.kafka.common.TopicPartition> partitions;
        public java.lang.String topicPrefix;
        public java.lang.String resetStrategy;
        public java.util.Map<java.lang.String, java.util.List<org.apache.kafka.common.PartitionInfo>> topicPartitions;

        @Setup(Level.Trial)
        public void setup() {
            resetStrategy = "earliest";
            topicPrefix = "benchmark-topic";
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(
                org.apache.kafka.clients.consumer.OffsetResetStrategy.valueOf(
                    resetStrategy.toUpperCase(java.util.Locale.ROOT)
                )
            );
            partitions = new java.util.ArrayList<>(itemCount);
            topicPartitions = new java.util.HashMap<>();

            for (int i = 0; i < itemCount; i++) {
                java.lang.String topic = topicPrefix + (i % 7);
                org.apache.kafka.common.TopicPartition topicPartition =
                    new org.apache.kafka.common.TopicPartition(topic, i);
                partitions.add(topicPartition);

                java.util.List<org.apache.kafka.common.PartitionInfo> infos = topicPartitions.get(topic);
                if (infos == null) {
                    infos = new java.util.ArrayList<>();
                    topicPartitions.put(topic, infos);
                }
                infos.add(new org.apache.kafka.common.PartitionInfo(topic, i, null, null, null));
            }

            for (java.util.Map.Entry<java.lang.String, java.util.List<org.apache.kafka.common.PartitionInfo>> entry : topicPartitions.entrySet()) {
                consumer.updatePartitions(entry.getKey(), entry.getValue());
            }
            consumer.assign(partitions);
            consumer.pause(partitions);
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            consumer.resume(partitions);
            consumer.pause(partitions);
        }
    }

    @Benchmark
    public void resume(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.consumer);
        blackhole.consume(state.partitions);
        state.consumer.resume(state.partitions);
        blackhole.consume(state.consumer.paused());
    }
}