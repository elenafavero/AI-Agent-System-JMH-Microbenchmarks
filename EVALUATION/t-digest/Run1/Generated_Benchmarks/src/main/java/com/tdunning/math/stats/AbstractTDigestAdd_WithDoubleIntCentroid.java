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
public class AbstractTDigestAdd_WithDoubleIntCentroid {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        public com.tdunning.math.stats.AbstractTDigest digest;
        public double[] values;
        public int[] weights;
        public com.tdunning.math.stats.Centroid[] centroids;
        public double compression;
        public int idSeed;

        @Setup(Level.Iteration)
        public void setup() {
            compression = 100.0d;
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            values = new double[itemCount];
            weights = new int[itemCount];
            centroids = new com.tdunning.math.stats.Centroid[itemCount];
            idSeed = 1;
            for (int i = 0; i < itemCount; i++) {
                double value = ((i % 97) * 0.125d) + ((i % 11) * 0.03125d) + (itemCount * 0.0001d);
                int weight = 1 + (i % 7);
                values[i] = value;
                weights[i] = weight;
                centroids[i] = new com.tdunning.math.stats.Centroid(value + 0.5d, weight, idSeed++);
            }
        }
    }

    @Benchmark
    public void add(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            double value = state.values[i];
            int weight = state.weights[i];
            com.tdunning.math.stats.Centroid centroid = state.centroids[i];
            blackhole.consume(value);
            blackhole.consume(weight);
            blackhole.consume(centroid);
            state.digest.add(value, weight, centroid);
        }
        blackhole.consume(state.digest);
    }
}