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
public class AVLTreeDigestAdd_WithDoubleInt {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"50.0", "100.0"})
        public double compression;

        public com.tdunning.math.stats.AVLTreeDigest digest;
        public double[] values;
        public int weight;

        @Setup(Level.Trial)
        public void setUp() {
            digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
            values = new double[itemCount];
            weight = 1;
            double base = compression;
            double step = 0.5d + (compression / 1000.0d);
            for (int i = 0; i < itemCount; i++) {
                values[i] = base + i * step;
            }
        }

        @Setup(Level.Iteration)
        public void resetDigest() {
            digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
        }
    }

    @Benchmark
    public void add(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            state.digest.add(state.values[i], state.weight);
        }
        blackhole.consume(state.digest.size());
    }
}