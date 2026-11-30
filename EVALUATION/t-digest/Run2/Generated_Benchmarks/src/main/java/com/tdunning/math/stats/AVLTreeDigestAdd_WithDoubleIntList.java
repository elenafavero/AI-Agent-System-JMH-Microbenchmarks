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
public class AVLTreeDigestAdd_WithDoubleIntList {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"100.0", "200.0"})
        public double compression;

        @Param({"1", "3"})
        public int weight;

        @Param({"3", "8"})
        public int dataSize;

        public double[] values;
        public java.util.List<java.util.List<java.lang.Double>> dataLists;
        public com.tdunning.math.stats.AVLTreeDigest digest;
        public int nextIndex;

        @Setup(Level.Trial)
        public void setupTrial() {
            int size = Math.max(itemCount, 16);
            values = new double[size];
            for (int i = 0; i < size; i++) {
                values[i] = (i * 0.5d) + 0.123d;
            }

            dataLists = new java.util.ArrayList<java.util.List<java.lang.Double>>(size);
            for (int i = 0; i < size; i++) {
                java.util.ArrayList<java.lang.Double> data = new java.util.ArrayList<java.lang.Double>(dataSize);
                double base = values[i];
                for (int j = 0; j < dataSize; j++) {
                    data.add(java.lang.Double.valueOf(base + (j * 0.25d)));
                }
                dataLists.add(data);
            }
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
            nextIndex = 0;
        }
    }

    @Benchmark
    public void add(BenchmarkState state, Blackhole blackhole) {
        com.tdunning.math.stats.AVLTreeDigest digest = state.digest;
        int index = state.nextIndex;
        int maskBase = state.values.length;

        for (int i = 0; i < state.itemCount; i++) {
            int current = (index + i) % maskBase;
            digest.add(state.values[current], state.weight, state.dataLists.get(current));
        }

        state.nextIndex = (index + state.itemCount) % maskBase;
        blackhole.consume(digest);
        blackhole.consume(digest.size());
    }
}