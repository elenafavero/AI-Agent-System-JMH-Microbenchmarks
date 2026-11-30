package com.tdunning.math.stats;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class AVLTreeDigestQuantile_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "10000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        @Param({"0.01", "0.5", "0.99"})
        public double q;

        public com.tdunning.math.stats.AVLTreeDigest digest;
        public long seed;

        @Setup
        public void setup() {
            digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
            seed = 0x9E3779B97F4A7C15L;
            for (int i = 0; i < itemCount; i++) {
                seed = seed * 6364136223846793005L + 1442695040888963407L;
                double normalized = ((seed >>> 11) * 0x1.0p-53);
                double value = normalized * itemCount + (i % 17) * 0.5d;
                digest.add(value, 1);
            }
        }
    }

    @Benchmark
    public void quantile(BenchmarkState state, Blackhole blackhole) {
        blackhole.consume(state.digest.quantile(state.q));
    }
}