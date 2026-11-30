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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class TDigestCdf_WithDouble {
    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"100", "10000"})
        public int itemCount;

        public com.tdunning.math.stats.TDigest digest;
        public double[] queries;
        public double compression;
        public double baseValue;
        public double step;

        @Setup
        public void setup() {
            compression = 100.0d;
            baseValue = 1.0d;
            step = 0.5d;
            digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            for (int i = 0; i < itemCount; i++) {
                digest.add(baseValue + i * step);
            }
            digest.compress();
            queries = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                queries[i] = baseValue + (i + 0.25d) * step;
            }
        }
    }

    @Benchmark
    public void cdf(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.digest.cdf(state.queries[i]));
        }
    }
}