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
public class AVLTreeDigestAdd_WithDoubleIntList {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"50.0", "100.0"})
        public double compression;

        public double[] values;
        public int[] weights;
        public java.util.List<java.util.List<java.lang.Double>> dataLists;

        @Setup(Level.Trial)
        public void setup() {
            values = new double[itemCount];
            weights = new int[itemCount];
            dataLists = new java.util.ArrayList<java.util.List<java.lang.Double>>(itemCount);

            for (int i = 0; i < itemCount; i++) {
                double value = ((i * 31) % (itemCount + 17)) + ((i % 11) * 0.125) + 0.5;
                int weight = (i % 4) + 1;
                java.util.List<java.lang.Double> data = new java.util.ArrayList<java.lang.Double>(weight);
                for (int j = 0; j < weight; j++) {
                    data.add(java.lang.Double.valueOf(value + j * 0.0001));
                }
                values[i] = value;
                weights[i] = weight;
                dataLists.add(data);
            }
        }
    }

    @Benchmark
    public void add(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.AVLTreeDigest digest = new com.tdunning.math.stats.AVLTreeDigest(state.compression);
        digest.recordAllData();
        blackhole.consume(digest);

        for (int i = 0; i < state.itemCount; i++) {
            double value = state.values[i];
            int weight = state.weights[i];
            java.util.List<java.lang.Double> data = state.dataLists.get(i);
            digest.add(value, weight, data);
            blackhole.consume(value);
            blackhole.consume(weight);
            blackhole.consume(data);
        }

        blackhole.consume(digest.size());
        blackhole.consume(digest.centroidCount());
        blackhole.consume(digest.getMin());
        blackhole.consume(digest.getMax());
    }
}