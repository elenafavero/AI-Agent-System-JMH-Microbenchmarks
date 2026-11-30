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
public class MockConsumerSeek_WithTopicpartitionLong {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int offsetSeed;

        @Param({"topicA", "topicB"})
        public String topicName;

        @Param({"1", "7"})
        public int partitionNumber;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public org.apache.kafka.common.TopicPartition topicPartition;
        public long offsetValue;

        @Setup(Level.Trial)
        public void setup() {
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>("earliest");
            topicPartition = new org.apache.kafka.common.TopicPartition(topicName, partitionNumber);
            consumer.assign(java.util.Collections.singletonList(topicPartition));
            offsetValue = offsetSeed;
        }
    }

    @Benchmark
    public void benchmarkSeek(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.consumer);
        blackhole.consume(state.topicPartition);
        blackhole.consume(state.offsetValue);
        state.consumer.seek(state.topicPartition, state.offsetValue);
        blackhole.consume(state.consumer.position(state.topicPartition));
    }
}