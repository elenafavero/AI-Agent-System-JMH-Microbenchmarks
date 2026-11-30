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
public class MergingDigestAssmallbytes_WithBytebuffer {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "100.0"})
        public double compression;

        public com.tdunning.math.stats.MergingDigest digest;
        public java.nio.ByteBuffer buffer;
        public double valueBase;
        public double valueStep;

        @Setup(Level.Trial)
        public void setup() {
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            valueBase = compression * 0.5d + itemCount * 0.01d;
            valueStep = 1.0d / (itemCount + 1.0d);
            for (int i = 0; i < itemCount; i++) {
                digest.add(valueBase + i * valueStep);
            }
            buffer = java.nio.ByteBuffer.allocate(digest.smallByteSize());
        }
    }

    @Benchmark
    public void asSmallBytes(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.buffer.clear();
        blackhole.consume(state.digest);
        blackhole.consume(state.buffer);
        state.digest.asSmallBytes(state.buffer);
        blackhole.consume(state.buffer.position());
        blackhole.consume(state.buffer);
    }
}