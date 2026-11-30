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
public class AVLTreeDigestAdd_WithList {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public double compression;
        public java.util.List<com.tdunning.math.stats.TDigest> others;

        @Setup(Level.Iteration)
        public void setup() {
            compression = 100.0d;
            others = new java.util.ArrayList<com.tdunning.math.stats.TDigest>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                com.tdunning.math.stats.TDigest digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
                double base = i + 1.0d;
                digest.add(base, 1);
                digest.add(base + 0.25d, 2);
                digest.add(base + 0.5d, 3);
                others.add(digest);
            }
        }
    }

    @Benchmark
    public void add(BenchmarkState state, Blackhole blackhole) {
        com.tdunning.math.stats.AVLTreeDigest target = new com.tdunning.math.stats.AVLTreeDigest(state.compression);
        blackhole.consume(target);
        blackhole.consume(state.others);
        target.add(state.others);
        blackhole.consume(target);
        blackhole.consume(target.size());
        blackhole.consume(target.centroidCount());
        blackhole.consume(target.getMin());
        blackhole.consume(target.getMax());
    }
}