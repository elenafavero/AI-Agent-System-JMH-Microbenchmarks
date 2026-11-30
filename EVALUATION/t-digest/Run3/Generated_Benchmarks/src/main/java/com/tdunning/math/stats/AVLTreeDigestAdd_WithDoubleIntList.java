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
public class AVLTreeDigestAdd_WithDoubleIntList {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public double compression;
        public double[] values;
        public int weight;
        public java.util.List<java.lang.Double> data;
        public AVLTreeDigest digest;

        @Setup(Level.Iteration)
        public void setup() {
            compression = 100.0d;
            weight = 1;
            values = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = (i * 0.5d) + ((i % 7) * 0.01d) + 1.0d;
            }
            data = new java.util.ArrayList<java.lang.Double>(1);
            data.add(values[0]);
            digest = new AVLTreeDigest(compression);
        }
    }

    @Benchmark
    public void add(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        AVLTreeDigest digest = new AVLTreeDigest(state.compression);
        for (int i = 0; i < state.itemCount; i++) {
            digest.add(state.values[i], state.weight, state.data);
        }
        blackhole.consume(digest);
        blackhole.consume(digest.centroidCount());
    }
}