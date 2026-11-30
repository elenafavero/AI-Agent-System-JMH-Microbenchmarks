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
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class CentroidAdd_WithDoubleInt {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public com.tdunning.math.stats.Centroid centroid;
        public double[] values;
        public int[] weights;
        public double seedValue;
        public int seedWeight;

        @Setup(Level.Trial)
        public void setupTrial() {
            values = new double[itemCount];
            weights = new int[itemCount];
            seedValue = 123.456 + itemCount;
            seedWeight = 3 + (itemCount % 7);
            for (int i = 0; i < itemCount; i++) {
                values[i] = (i * 0.5) + 1.0 + (itemCount * 0.01);
                weights[i] = 1 + (i % 7);
            }
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            centroid = new com.tdunning.math.stats.Centroid(seedValue, seedWeight);
        }
    }

    @Benchmark
    public void add(BenchmarkState state, Blackhole blackhole) {
        com.tdunning.math.stats.Centroid centroid = state.centroid;
        blackhole.consume(centroid);
        double[] values = state.values;
        int[] weights = state.weights;
        for (int i = 0; i < state.itemCount; i++) {
            double x = values[i];
            int w = weights[i];
            blackhole.consume(x);
            blackhole.consume(w);
            centroid.add(x, w);
        }
        blackhole.consume(centroid.mean());
        blackhole.consume(centroid.count());
        blackhole.consume(centroid.id());
        blackhole.consume(centroid);
    }
}