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
public class MockConsumerAssign_WithCollection {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public java.util.Collection<org.apache.kafka.common.TopicPartition> partitions;
        public java.lang.String topicPrefix;
        public int partitionModulo;

        @Setup(Level.Trial)
        public void setupTrial() {
            topicPrefix = "topic";
            partitionModulo = 32;
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST);
            java.util.ArrayList<org.apache.kafka.common.TopicPartition> data = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                data.add(new org.apache.kafka.common.TopicPartition(topicPrefix + (i % partitionModulo), i));
            }
            partitions = data;
        }
    }

    @Benchmark
    public void assign(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.Collection<org.apache.kafka.common.TopicPartition> input = state.partitions;
        org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer = state.consumer;
        blackhole.consume(input);
        blackhole.consume(consumer);
        consumer.assign(input);
        blackhole.consume(consumer.assignment());
    }
}