package org.apache.kafka.clients.consumer;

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

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MockConsumerPause_WithCollection {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int partitionCount;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public java.util.Collection<org.apache.kafka.common.TopicPartition> partitions;
        public java.lang.String topic;
        public java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> beginningOffsets;

        @Setup
        public void setup() {
            topic = new java.lang.String("benchmark-topic");
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST);
            java.util.List<org.apache.kafka.common.TopicPartition> topicPartitions = new java.util.ArrayList<>(partitionCount);
            beginningOffsets = new java.util.HashMap<>(partitionCount);
            for (int i = 0; i < partitionCount; i++) {
                org.apache.kafka.common.TopicPartition topicPartition = new org.apache.kafka.common.TopicPartition(topic, i);
                topicPartitions.add(topicPartition);
                beginningOffsets.put(topicPartition, (long) i);
            }
            consumer.assign(topicPartitions);
            consumer.updateBeginningOffsets(beginningOffsets);
            partitions = topicPartitions;
        }
    }

    @Benchmark
    public void pause(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.consumer);
        blackhole.consume(state.partitions);
        for (org.apache.kafka.common.TopicPartition partition : state.partitions) {
            blackhole.consume(partition);
        }
        state.consumer.pause(state.partitions);
        blackhole.consume(state.consumer.paused());
    }
}