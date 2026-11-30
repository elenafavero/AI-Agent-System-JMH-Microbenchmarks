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
public class MockConsumerPartitionsfor_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int partitionCount;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public java.lang.String topic;

        @Setup(Level.Trial)
        public void setup() {
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>("earliest");
            topic = "benchmark-topic-" + partitionCount;

            java.util.List<org.apache.kafka.common.PartitionInfo> partitionInfos = new java.util.ArrayList<>(partitionCount);
            for (int i = 0; i < partitionCount; i++) {
                partitionInfos.add(new org.apache.kafka.common.PartitionInfo(topic, i, null, null, null));
            }
            consumer.updatePartitions(topic, partitionInfos);
        }
    }

    @Benchmark
    public void partitionsFor(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String topicValue = state.topic;
        blackhole.consume(topicValue);
        java.util.List<org.apache.kafka.common.PartitionInfo> result = state.consumer.partitionsFor(topicValue);
        blackhole.consume(result);
        for (org.apache.kafka.common.PartitionInfo partitionInfo : result) {
            blackhole.consume(partitionInfo);
        }
    }
}