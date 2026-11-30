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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(java.util.concurrent.TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = java.util.concurrent.TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = java.util.concurrent.TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class KafkaConsumerPause_WithCollection {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int partitionCount;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public java.util.Collection<org.apache.kafka.common.TopicPartition> partitions;
        public java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> beginningOffsets;
        public java.lang.String topic;

        @Setup(Level.Trial)
        public void setup() {
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST);
            topic = "benchmark-topic";
            java.util.List<org.apache.kafka.common.TopicPartition> partitionList = new java.util.ArrayList<>(partitionCount);
            java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> offsets = new java.util.HashMap<>(partitionCount);
            for (int i = 0; i < partitionCount; i++) {
                org.apache.kafka.common.TopicPartition topicPartition = new org.apache.kafka.common.TopicPartition(topic, i);
                partitionList.add(topicPartition);
                offsets.put(topicPartition, (long) (i + 1));
            }
            consumer.assign(partitionList);
            consumer.updateBeginningOffsets(offsets);
            consumer.pause(partitionList);
            partitions = partitionList;
            beginningOffsets = offsets;
        }
    }

    @Benchmark
    public void pause(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.consumer);
        blackhole.consume(state.partitions);
        blackhole.consume(state.beginningOffsets);
        state.consumer.resume(state.partitions);
        blackhole.consume(state.consumer.paused());
        state.consumer.pause(state.partitions);
        blackhole.consume(state.consumer.paused());
    }
}