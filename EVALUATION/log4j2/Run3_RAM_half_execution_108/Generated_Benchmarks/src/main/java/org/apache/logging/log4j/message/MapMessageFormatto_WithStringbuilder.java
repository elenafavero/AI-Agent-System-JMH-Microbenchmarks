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

        @Param({"10", "1000"})
        public int entryCount;

        public org.apache.logging.log4j.message.MapMessage<?, java.lang.String> message;
        public java.lang.StringBuilder buffer;
        public int bufferCapacity;

        @Setup(Level.Trial)
        public void setup() {
            java.util.Map<java.lang.String, java.lang.String> map = new java.util.TreeMap<>();
            for (int i = 0; i < entryCount; i++) {
                map.put("key" + i + "_segment_" + (i % 17), "value" + i + "_payload_" + (i % 31));
            }
            message = new org.apache.logging.log4j.message.MapMessage<>(map);
            bufferCapacity = java.lang.Math.max(256, entryCount * 32);
            buffer = new java.lang.StringBuilder(bufferCapacity);
        }

        @Setup(Level.Invocation)
        public void resetBuffer() {
            buffer.setLength(0);
        }
    }

    @Benchmark
    public void formatTo(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.message.MapMessage<?, java.lang.String> message = state.message;
        java.lang.StringBuilder buffer = state.buffer;
        blackhole.consume(message);
        blackhole.consume(buffer);
        message.formatTo(buffer);
        blackhole.consume(buffer.length());
        blackhole.consume(buffer);
        blackhole.consume(buffer.toString());
    }
}