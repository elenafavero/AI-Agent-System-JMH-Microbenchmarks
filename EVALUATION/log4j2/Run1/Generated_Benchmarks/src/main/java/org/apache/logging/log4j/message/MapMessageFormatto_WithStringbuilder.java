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
public class MapMessageFormatto_WithStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int entryCount;

        public org.apache.logging.log4j.message.MapMessage<?, java.lang.String> message;
        public java.lang.StringBuilder buffer;

        @Setup(Level.Trial)
        public void setup() {
            java.util.Map<java.lang.String, java.lang.String> map = new java.util.TreeMap<>();
            for (int i = 0; i < entryCount; i++) {
                map.put("key" + i, "value" + i);
            }
            message = new org.apache.logging.log4j.message.MapMessage<>(map);
            buffer = new java.lang.StringBuilder(entryCount * 16);
        }

        @Setup(Level.Invocation)
        public void resetBuffer() {
            buffer.setLength(0);
        }
    }

    @Benchmark
    public void formatTo(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.message);
        blackhole.consume(state.buffer);
        state.message.formatTo(state.buffer);
        blackhole.consume(state.buffer);
        blackhole.consume(state.buffer.length());
        blackhole.consume(state.buffer.toString());
    }
}