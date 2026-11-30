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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class TDigestAdd_WithList {
    @Param({"10", "1000"})
    public int itemCount;

    public double compression;
    public java.util.List<com.tdunning.math.stats.TDigest> others;
    public double witness;

    @Setup(Level.Trial)
    public void setup() {
        compression = 100.0;
    }

    @Setup(Level.Iteration)
    public void setupIteration() {
        others = new java.util.ArrayList<com.tdunning.math.stats.TDigest>(itemCount);
        for (int i = 0; i < itemCount; i++) {
            com.tdunning.math.stats.TDigest digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            double base = i + 1.0;
            digest.add(base);
            digest.add(base + 0.25);
            digest.add(base + 0.5);
            others.add(digest);
        }
        witness = 0.0;
    }

    @Benchmark
    public void add() {
        com.tdunning.math.stats.TDigest target = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
        target.add(others);
        witness = target.size() + target.centroidCount() + target.getMin() + target.getMax();
    }
}