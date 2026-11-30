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
public class MergingDigestAsbytes_WithBytebuffer {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public com.tdunning.math.stats.MergingDigest digest;
        public java.nio.ByteBuffer buffer;
        public double valueSeed;
        public int weightSeed;

        @Setup(Level.Trial)
        public void setup() {
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            valueSeed = 0.123456789d;
            weightSeed = 1;
            for (int i = 0; i < itemCount; i++) {
                double value = valueSeed + (i * 0.5d) + ((i % 17) * 0.03125d);
                int weight = weightSeed + (i % 7);
                digest.add(value, weight);
            }
            buffer = java.nio.ByteBuffer.allocate(digest.byteSize());
        }

        @Setup(Level.Invocation)
        public void resetBuffer() {
            buffer.clear();
        }
    }

    @Benchmark
    public void asBytes(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.digest);
        blackhole.consume(state.buffer);
        state.digest.asBytes(state.buffer);
        blackhole.consume(state.buffer.position());
        blackhole.consume(state.buffer);
    }
}