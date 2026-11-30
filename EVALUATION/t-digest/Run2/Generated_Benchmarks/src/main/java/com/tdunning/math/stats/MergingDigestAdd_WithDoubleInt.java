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
public class MergingDigestAdd_WithDoubleInt {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"50.0", "100.0"})
        public double compression;

        public com.tdunning.math.stats.MergingDigest digest;
        public double[] values;
        public int weight;

        @Setup(Level.Iteration)
        public void setUp() {
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            values = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = ((i * 1103515245L + 12345L) & 0x7fffffffL) / (double) Integer.MAX_VALUE;
            }
            weight = 1;
        }
    }

    @Benchmark
    public void add(BenchmarkState state, Blackhole blackhole) {
        com.tdunning.math.stats.MergingDigest digest = state.digest;
        double[] values = state.values;
        int weight = state.weight;
        for (int i = 0; i < state.itemCount; i++) {
            digest.add(values[i], weight);
        }
        blackhole.consume(digest.size());
    }
}