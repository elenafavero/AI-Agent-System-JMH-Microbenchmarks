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
public class TDigestCentroids_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "10000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public com.tdunning.math.stats.TDigest digest;
        public double seed;

        @Setup(Level.Trial)
        public void setup() {
            digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            seed = compression * 0.123456789d + itemCount;
            for (int i = 0; i < itemCount; i++) {
                seed = seed * 1.6180339887498948d + 0.2718281828459045d;
                seed = seed - java.lang.Math.floor(seed);
                double value = ((i % 17) * 0.5d) + seed;
                digest.add(value);
            }
            digest.compress();
        }
    }

    @Benchmark
    public void centroids(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.Collection<com.tdunning.math.stats.Centroid> centroids = state.digest.centroids();
        blackhole.consume(centroids);
        for (com.tdunning.math.stats.Centroid centroid : centroids) {
            blackhole.consume(centroid.mean());
            blackhole.consume(centroid.count());
        }
    }
}