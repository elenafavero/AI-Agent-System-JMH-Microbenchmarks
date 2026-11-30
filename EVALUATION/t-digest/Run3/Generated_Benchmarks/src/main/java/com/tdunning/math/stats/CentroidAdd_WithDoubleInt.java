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
public class CentroidAdd_WithDoubleInt {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        public double[] values;
        public int[] weights;
        public double seedValue;
        public int seedWeight;

        @Setup(Level.Iteration)
        public void setup() {
            values = new double[itemCount];
            weights = new int[itemCount];
            seedValue = 1.0d;
            seedWeight = 1;
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 0.5d;
                weights[i] = (i % 7) + 1;
            }
        }
    }

    @Benchmark
    public void add(BenchmarkState state, Blackhole blackhole) {
        com.tdunning.math.stats.Centroid centroid =
                new com.tdunning.math.stats.Centroid(state.seedValue, state.seedWeight);
        double[] values = state.values;
        int[] weights = state.weights;
        for (int i = 0; i < state.itemCount; i++) {
            centroid.add(values[i], weights[i]);
        }
        blackhole.consume(centroid.count());
        blackhole.consume(centroid.mean());
        blackhole.consume(centroid);
    }
}