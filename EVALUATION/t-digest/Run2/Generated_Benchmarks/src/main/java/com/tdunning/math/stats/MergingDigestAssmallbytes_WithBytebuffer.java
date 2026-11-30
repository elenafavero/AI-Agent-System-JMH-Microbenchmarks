package com.tdunning.math.stats;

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
public class MergingDigestAssmallbytes_WithBytebuffer {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public com.tdunning.math.stats.MergingDigest digest;
        public java.nio.ByteBuffer buffer;
        public double valueSeed;

        @Setup(Level.Iteration)
        public void setup() {
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            valueSeed = compression;
            for (int i = 0; i < itemCount; i++) {
                valueSeed = valueSeed * 1.000001d + 0.6180339887498949d;
                digest.add(valueSeed);
            }
            buffer = java.nio.ByteBuffer.allocate(digest.smallByteSize());
        }
    }

    @Benchmark
    public void asSmallBytes(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.buffer.clear();
        state.digest.asSmallBytes(state.buffer);
        blackhole.consume(state.buffer.position());
    }
}