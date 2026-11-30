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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@org.openjdk.jmh.annotations.Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MergingDigestCdf_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1000", "10000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public com.tdunning.math.stats.MergingDigest digest;
        public double[] queries;
        public double inputBase;
        public double queryScale;

        @Setup(Level.Trial)
        public void setUp() {
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            inputBase = 0.37d;
            queryScale = 0.13d;

            for (int i = 0; i < itemCount; i++) {
                double value = ((i * queryScale) % 1000.0d) + inputBase + ((i & 15) * 0.01d);
                digest.add(value);
            }
            digest.compress();

            queries = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                queries[i] = ((i * 0.17d) % 1000.0d) + inputBase + ((i & 7) * 0.02d);
            }
        }
    }

    @Benchmark
    public void cdf(com.tdunning.math.stats.MergingDigestCdf_WithDouble.BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.digest.cdf(state.queries[i]));
        }
    }
}