package com.tdunning.math.stats;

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
public class TDigestAssmallbytes_WithBytebuffer {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public com.tdunning.math.stats.TDigest digest;
        public java.nio.ByteBuffer buffer;
        public double valueSeed;

        @Setup(Level.Trial)
        public void setup() {
            digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            valueSeed = compression;
            for (int i = 0; i < itemCount; i++) {
                valueSeed = valueSeed * 1.0000001d + 0.6180339887498949d;
                digest.add((i % 97) + (valueSeed % 1.0d));
            }
            buffer = java.nio.ByteBuffer.allocate(digest.smallByteSize());
        }

        @Setup(Level.Invocation)
        public void resetBuffer() {
            buffer.clear();
        }
    }

    @Benchmark
    public void asSmallBytes(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.digest.asSmallBytes(state.buffer);
        blackhole.consume(state.buffer.position());
    }
}