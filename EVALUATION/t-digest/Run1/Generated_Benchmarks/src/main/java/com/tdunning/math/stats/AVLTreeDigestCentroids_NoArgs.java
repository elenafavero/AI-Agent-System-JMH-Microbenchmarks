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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class AVLTreeDigestCentroids_NoArgs {

    @Param({"100", "1000"})
    public int itemCount;

    @Param({"50.0", "200.0"})
    public double compression;

    public com.tdunning.math.stats.AVLTreeDigest digest;
    public java.util.Random random;
    public double valueRange;

    @Setup(Level.Trial)
    public void setup() {
        digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
        random = new java.util.Random(12345L + itemCount);
        valueRange = compression * 100.0 + itemCount;
        for (int i = 0; i < itemCount; i++) {
            digest.add(random.nextDouble() * valueRange, 1);
        }
    }

    @Benchmark
    public void centroids(org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.Collection<com.tdunning.math.stats.Centroid> centroids = digest.centroids();
        blackhole.consume(centroids);
        for (com.tdunning.math.stats.Centroid centroid : centroids) {
            blackhole.consume(centroid);
            blackhole.consume(centroid.mean());
            blackhole.consume(centroid.count());
        }
    }
}