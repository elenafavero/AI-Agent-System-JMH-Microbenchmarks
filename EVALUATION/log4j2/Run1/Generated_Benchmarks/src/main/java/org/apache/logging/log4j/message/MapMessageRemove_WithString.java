package org.apache.logging.log4j.message;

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
public class MapMessageRemove_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public java.lang.String removableKey;
        public java.util.Map<java.lang.String, java.lang.String> sourceData;
        public org.apache.logging.log4j.message.MapMessage<?, java.lang.String> mapMessage;

        @Setup(Level.Trial)
        public void setupTrial() {
            sourceData = new java.util.HashMap<>();
            for (int i = 0; i < itemCount; i++) {
                sourceData.put("key-" + i, "value-" + i);
            }
            removableKey = "key-" + (itemCount / 2);
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            mapMessage = new org.apache.logging.log4j.message.MapMessage<>(sourceData);
        }
    }

    @Benchmark
    public void remove(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String before = state.mapMessage.get(state.removableKey);
        blackhole.consume(before);
        java.lang.String removed = state.mapMessage.remove(state.removableKey);
        blackhole.consume(removed);
        java.lang.String after = state.mapMessage.get(state.removableKey);
        blackhole.consume(after);
        java.util.Map<java.lang.String, java.lang.String> remainingData = state.mapMessage.getData();
        blackhole.consume(remainingData);
    }
}