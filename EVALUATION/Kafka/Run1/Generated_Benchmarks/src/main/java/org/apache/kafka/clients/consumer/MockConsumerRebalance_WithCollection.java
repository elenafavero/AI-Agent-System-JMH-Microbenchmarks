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
public class MockConsumerRebalance_WithCollection {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public java.util.List<org.apache.kafka.common.TopicPartition> assignment;
        public java.util.List<org.apache.kafka.common.TopicPartition> alternateAssignment;
        public java.lang.String topicA;
        public java.lang.String topicB;

        @Setup(Level.Trial)
        public void setup() {
            topicA = new java.lang.String("benchmark-topic-a");
            topicB = new java.lang.String("benchmark-topic-b");
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST);
            assignment = new java.util.ArrayList<>(itemCount);
            alternateAssignment = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                assignment.add(new org.apache.kafka.common.TopicPartition(topicA, i));
                alternateAssignment.add(new org.apache.kafka.common.TopicPartition(topicB, i));
            }
            consumer.subscribe(java.util.Arrays.asList(topicA, topicB));
            consumer.rebalance(assignment);
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            consumer.rebalance(assignment);
        }
    }

    @Benchmark
    public void rebalance(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.Collection<org.apache.kafka.common.TopicPartition> input = state.alternateAssignment;
        blackhole.consume(input);
        blackhole.consume(state.consumer);
        state.consumer.rebalance(input);
        blackhole.consume(state.consumer.assignment());
    }
}