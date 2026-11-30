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
public class MergingDigestCdf_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        //@Param({"100", "1000"})
        @Param({"100"})
        public int itemCount;

        //@Param({"50.0", "200.0"})
        @Param({"50.0"})
        public double compression;

        public com.tdunning.math.stats.MergingDigest digest;
        public double[] queries;
        public java.util.Random random;
        public double queryScale;
        public double queryOffset;

        @Setup(Level.Trial)
        public void setup() {
            random = new java.util.Random(123456789L);
            queryScale = 1200.0;
            queryOffset = -100.0;
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            queries = new double[itemCount];

            for (int i = 0; i < itemCount; i++) {
                double value = generateValue(i);
                digest.add(value);
                queries[i] = queryOffset + random.nextDouble() * queryScale;
            }

            digest.compress();
        }

        private double generateValue(int index) {
            double base = random.nextDouble() * 1000.0;
            double wave = (index % 31) * 0.5;
            return base + wave;
        }
    }

    @Benchmark
    public void cdf(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.MergingDigest digest = state.digest;
        double[] queries = state.queries;

        for (int i = 0; i < state.itemCount; i++) {
            double query = queries[i];
            blackhole.consume(query);
            double result = digest.cdf(query);
            blackhole.consume(result);
        }

        blackhole.consume(digest);
        blackhole.consume(queries);
    }
}