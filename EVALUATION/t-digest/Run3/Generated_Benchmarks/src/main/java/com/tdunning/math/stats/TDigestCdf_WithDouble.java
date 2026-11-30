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
public class TDigestCdf_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "100.0"})
        public double compression;

        public com.tdunning.math.stats.TDigest digest;
        public double[] queries;
        public double queryValue;

        @Setup(Level.Trial)
        public void setup() {
            digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            for (int i = 0; i < itemCount; i++) {
                double value = ((i * 31) % (itemCount + 17)) + ((i % 11) * 0.1);
                digest.add(value);
            }

            queries = new double[itemCount + 4];
            queries[0] = -1.0;
            queries[1] = 0.0;
            for (int i = 0; i < itemCount; i++) {
                queries[i + 2] = ((i * 17) % (itemCount + 23)) + ((i % 7) * 0.05);
            }
            queries[itemCount + 2] = itemCount * 0.5;
            queries[itemCount + 3] = itemCount + 50.0;
            queryValue = queries[(itemCount + 4) / 2];
        }
    }

    @Benchmark
    public void cdf(com.tdunning.math.stats.TDigestCdf_WithDouble.BenchmarkState state, Blackhole blackhole) {
        blackhole.consume(state.digest.cdf(state.queryValue));
    }

    @Benchmark
    public void cdfBatch(com.tdunning.math.stats.TDigestCdf_WithDouble.BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.queries.length; i++) {
            blackhole.consume(state.digest.cdf(state.queries[i]));
        }
    }
}