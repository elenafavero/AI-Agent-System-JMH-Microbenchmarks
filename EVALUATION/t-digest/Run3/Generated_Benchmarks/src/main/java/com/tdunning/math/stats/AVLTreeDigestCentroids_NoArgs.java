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
public class AVLTreeDigestCentroids_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public com.tdunning.math.stats.AVLTreeDigest digest;
        public double baseValue;
        public int weight;

        @Setup(Level.Trial)
        public void setup() {
            digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
            baseValue = compression * 0.1d;
            weight = 1;
            for (int i = 0; i < itemCount; i++) {
                digest.add(baseValue + ((i * 31) % (itemCount + 17)) * 0.01d, weight);
            }
        }
    }

    @Benchmark
    public void centroids(BenchmarkState state, Blackhole blackhole) {
        java.util.Collection<com.tdunning.math.stats.Centroid> centroids = state.digest.centroids();
        blackhole.consume(centroids);
    }

    @Benchmark
    public void centroidsAndIterate(BenchmarkState state, Blackhole blackhole) {
        java.util.Collection<com.tdunning.math.stats.Centroid> centroids = state.digest.centroids();
        for (com.tdunning.math.stats.Centroid centroid : centroids) {
            blackhole.consume(centroid.count());
            blackhole.consume(centroid.mean());
        }
    }
}