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
public class MergingDigestAdd_WithList {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public double compression;
        public int valuesPerDigest;
        public java.util.List<com.tdunning.math.stats.TDigest> others;
        public int index;

        @Setup(Level.Trial)
        public void setup() {
            compression = 100.0d;
            valuesPerDigest = 128;
            others = new java.util.ArrayList<com.tdunning.math.stats.TDigest>(itemCount);
            java.util.Random random = new java.util.Random(12345L);
            for (int i = 0; i < itemCount; i++) {
                com.tdunning.math.stats.MergingDigest digest = new com.tdunning.math.stats.MergingDigest(compression);
                for (int j = 0; j < valuesPerDigest; j++) {
                    digest.add(random.nextDouble() * 1000.0d + i);
                }
                others.add(digest);
            }
            index = 0;
        }
    }

    @Benchmark
    public int add(BenchmarkState state) {
        com.tdunning.math.stats.MergingDigest target = new com.tdunning.math.stats.MergingDigest(state.compression);
        target.add(state.others);
        state.index += target.centroidCount();
        return state.index;
    }
}