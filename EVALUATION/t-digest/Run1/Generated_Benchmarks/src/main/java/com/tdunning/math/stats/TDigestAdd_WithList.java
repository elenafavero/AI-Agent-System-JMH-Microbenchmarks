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
public class TDigestAdd_WithList {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int itemCount;

        @Param({"50.0", "100.0"})
        public double compression;

        public java.util.List<com.tdunning.math.stats.TDigest> others;
        public com.tdunning.math.stats.TDigest target;
        public double baseValue;
        public double valueStep;

        @Setup(Level.Trial)
        public void setup() {
            baseValue = 1.0d;
            valueStep = 0.5d;
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            target = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            others = new java.util.ArrayList<com.tdunning.math.stats.TDigest>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                com.tdunning.math.stats.TDigest digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
                double value1 = baseValue + i * valueStep;
                double value2 = value1 + 0.25d;
                double value3 = value2 + 0.25d;
                digest.add(value1, 1);
                digest.add(value2, 1);
                digest.add(value3, 1);
                others.add(digest);
            }
        }
    }

    @Benchmark
    public void addWithList(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.target);
        blackhole.consume(state.others);
        for (com.tdunning.math.stats.TDigest digest : state.others) {
            blackhole.consume(digest);
        }
        state.target.add(state.others);
        blackhole.consume(state.target);
        blackhole.consume(state.target.size());
        blackhole.consume(state.target.centroidCount());
        blackhole.consume(state.target.getMin());
        blackhole.consume(state.target.getMax());
    }
}