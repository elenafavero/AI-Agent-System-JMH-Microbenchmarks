package com.tdunning.math.stats;

import java.util.concurrent.TimeUnit;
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

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MergingDigestQuantile_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        @Param({"0.5", "0.99"})
        public double q;

        public com.tdunning.math.stats.MergingDigest digest;
        public double seed;

        @Setup
        public void setup() {
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            seed = 0.123456789d;
            for (int i = 0; i < itemCount; i++) {
                seed = seed * 1.3141592653589793d + 0.2718281828459045d;
                double value = (seed - java.lang.Math.floor(seed)) * itemCount;
                digest.add(value);
            }
        }
    }

    @Benchmark
    public void quantile(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        double result = state.digest.quantile(state.q);
        blackhole.consume(result);
    }
}