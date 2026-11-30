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
public class MockConsumerSeektoend_WithCollection {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int partitionCount;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public java.util.Collection<org.apache.kafka.common.TopicPartition> partitions;
        public java.lang.String topic;
        public org.apache.kafka.clients.consumer.OffsetResetStrategy offsetResetStrategy;

        @Setup(Level.Trial)
        public void setup() {
            topic = "benchmark-topic";
            offsetResetStrategy = org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST;
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(offsetResetStrategy);

            java.util.List<org.apache.kafka.common.PartitionInfo> partitionInfos = new java.util.ArrayList<>(partitionCount);
            java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> endOffsets = new java.util.HashMap<>(partitionCount);
            java.util.List<org.apache.kafka.common.TopicPartition> topicPartitions = new java.util.ArrayList<>(partitionCount);

            for (int i = 0; i < partitionCount; i++) {
                org.apache.kafka.common.PartitionInfo partitionInfo =
                    new org.apache.kafka.common.PartitionInfo(topic, i, null, null, null);
                org.apache.kafka.common.TopicPartition topicPartition =
                    new org.apache.kafka.common.TopicPartition(topic, i);
                java.lang.Long endOffset = (long) (i + 1);

                partitionInfos.add(partitionInfo);
                topicPartitions.add(topicPartition);
                endOffsets.put(topicPartition, endOffset);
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
        state.consumer.seekToEnd(state.partitions);
        blackhole.consume(state.consumer.position(((java.util.List<org.apache.kafka.common.TopicPartition>) state.partitions).get(0)));
    }
}