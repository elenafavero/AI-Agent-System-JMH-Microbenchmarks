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
public class MergingDigestCentroids_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public com.tdunning.math.stats.MergingDigest digest;
        public double[] values;
        public double checksumSeed;

        @Setup(Level.Trial)
        public void setup() {
            values = new double[itemCount];
            checksumSeed = compression * 0.001d + itemCount * 0.000001d;
            for (int i = 0; i < itemCount; i++) {
                double x = ((i * 0.6180339887498949d) + checksumSeed) % 1.0d;
                values[i] = x * itemCount + (i % 17) * 0.25d;
            }

            digest = new com.tdunning.math.stats.MergingDigest(compression);
            for (int i = 0; i < itemCount; i++) {
                digest.add(values[i]);
            }
        }
    }

    @Benchmark
    public void centroids(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.Collection<com.tdunning.math.stats.Centroid> centroids = state.digest.centroids();
        blackhole.consume(centroids);

        int size = centroids.size();
        blackhole.consume(size);

        java.util.Iterator<com.tdunning.math.stats.Centroid> iterator = centroids.iterator();
        blackhole.consume(iterator);

        while (iterator.hasNext()) {
            com.tdunning.math.stats.Centroid centroid = iterator.next();
            blackhole.consume(centroid);

            double mean = centroid.mean();
            blackhole.consume(mean);

            int count = centroid.count();
            blackhole.consume(count);

            blackhole.consume(mean + count);
        }
    }
}