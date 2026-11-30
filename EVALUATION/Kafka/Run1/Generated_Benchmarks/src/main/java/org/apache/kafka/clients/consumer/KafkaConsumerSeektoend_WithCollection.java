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
public class KafkaConsumerSeektoend_WithCollection {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int partitionCount;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public java.util.Collection<org.apache.kafka.common.TopicPartition> partitions;
        public java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> endOffsets;
        public java.lang.String topic;

        @Setup(Level.Trial)
        public void setup() {
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(
                    org.apache.kafka.clients.consumer.internals.AutoOffsetResetStrategy.EARLIEST.name()
            );
            topic = "benchmark-topic";

            java.util.List<org.apache.kafka.common.PartitionInfo> partitionInfos = new java.util.ArrayList<>(partitionCount);
            java.util.List<org.apache.kafka.common.TopicPartition> topicPartitions = new java.util.ArrayList<>(partitionCount);
            endOffsets = new java.util.HashMap<>(partitionCount * 2);

            for (int i = 0; i < partitionCount; i++) {
                partitionInfos.add(new org.apache.kafka.common.PartitionInfo(topic, i, null, null, null));
                org.apache.kafka.common.TopicPartition topicPartition = new org.apache.kafka.common.TopicPartition(topic, i);
                topicPartitions.add(topicPartition);
                endOffsets.put(topicPartition, (long) (i + 1000));
            }

            consumer.updatePartitions(topic, partitionInfos);
            consumer.assign(topicPartitions);
            consumer.updateEndOffsets(endOffsets);
            partitions = topicPartitions;
        }
    }

    @Benchmark
    public void seekToEnd(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.consumer);
        blackhole.consume(state.partitions);
        blackhole.consume(state.endOffsets);
        state.consumer.seekToEnd(state.partitions);
        for (org.apache.kafka.common.TopicPartition topicPartition : state.partitions) {
            blackhole.consume(topicPartition);
            blackhole.consume(state.consumer.position(topicPartition));
        }
    }
}