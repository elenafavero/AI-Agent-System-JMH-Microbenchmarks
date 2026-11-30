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
public class MockConsumerSubscribe_WithCollection {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int topicCount;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public java.util.Collection<java.lang.String> topics;
        public java.lang.String offsetResetStrategy;

        @Setup(Level.Trial)
        public void setup() {
            offsetResetStrategy = org.apache.kafka.clients.consumer.internals.AutoOffsetResetStrategy.EARLIEST.name();
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(offsetResetStrategy);
            java.util.ArrayList<java.lang.String> topicList = new java.util.ArrayList<>(topicCount);
            for (int i = 0; i < topicCount; i++) {
                topicList.add("topic-" + i);
            }
            topics = topicList;
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            consumer.unsubscribe();
        }
    }

    @Benchmark
    public void subscribe(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.consumer);
        blackhole.consume(state.topics);
        state.consumer.subscribe(state.topics);
        blackhole.consume(state.consumer.subscription());
    }
}