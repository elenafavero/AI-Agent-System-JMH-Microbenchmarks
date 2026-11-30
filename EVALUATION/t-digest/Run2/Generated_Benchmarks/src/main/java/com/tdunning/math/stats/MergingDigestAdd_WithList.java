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
public class MergingDigestAdd_WithList {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int itemCount;

        @Param({"50.0", "100.0"})
        public double compression;

        @Param({"64", "128"})
        public int valuesPerDigest;

        public java.util.List<com.tdunning.math.stats.TDigest> others;

        @Setup(Level.Iteration)
        public void setupIteration() {
            others = new java.util.ArrayList<com.tdunning.math.stats.TDigest>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                com.tdunning.math.stats.TDigest digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
                double base = (double) i * valuesPerDigest;
                for (int j = 0; j < valuesPerDigest; j++) {
                    digest.add(base + j + 0.5, 1);
                }
                others.add(digest);
            }
        }
    }

    @Benchmark
    public void add(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.MergingDigest target = new com.tdunning.math.stats.MergingDigest(state.compression);
        target.add(state.others);
        double witness = target.centroidCount() + target.size() + target.quantile(0.5);
        blackhole.consume(witness);
    }
}