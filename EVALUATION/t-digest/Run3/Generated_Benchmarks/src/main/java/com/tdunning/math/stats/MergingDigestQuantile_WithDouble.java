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
import org.openjdk.jmh.infra.Blackhole;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MergingDigestQuantile_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        //@Param({"100", "1000"})
        @Param({"100"})
        public int itemCount;

        //@Param({"50.0", "200.0"})
        @Param({"50.0"})
        public double compression;

        //@Param({"0.01", "0.5", "0.99"})
        @Param({"0.01"})
        public double q;

        public com.tdunning.math.stats.MergingDigest digest;
        public long seed;

        @Setup(Level.Trial)
        public void setUp() {
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            seed = 123456789L + itemCount;
            for (int i = 0; i < itemCount; i++) {
                seed = seed * 6364136223846793005L + 1442695040888963407L;
                double value = ((seed >>> 11) * 0x1.0p-53) * itemCount;
                digest.add(value);
            }
        }
    }

    @Benchmark
    public void quantile(BenchmarkState state, Blackhole blackhole) {
        blackhole.consume(state.digest.quantile(state.q));
    }
}