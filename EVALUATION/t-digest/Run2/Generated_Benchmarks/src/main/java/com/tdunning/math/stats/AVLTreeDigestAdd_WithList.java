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
public class AVLTreeDigestAdd_WithList {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public double compression;
        public java.util.List<com.tdunning.math.stats.TDigest> others;
        public int nextIndex;

        @Setup(Level.Trial)
        public void setupTrial() {
            compression = 100.0;
            others = new java.util.ArrayList<com.tdunning.math.stats.TDigest>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                com.tdunning.math.stats.TDigest digest = com.tdunning.math.stats.TDigest.createAvlTreeDigest(compression);
                double base = i * 10.0;
                for (int j = 0; j < 32; j++) {
                    digest.add(base + j, 1);
                }
                others.add(digest);
            }
            nextIndex = 0;
        }
    }

    @State(Scope.Thread)
    public static class DigestState {
        public com.tdunning.math.stats.AVLTreeDigest digest;

        @Setup(Level.Invocation)
        public void setup() {
            digest = new com.tdunning.math.stats.AVLTreeDigest(100.0);
        }
    }

    @Benchmark
    public void add(BenchmarkState benchmarkState, DigestState digestState, org.openjdk.jmh.infra.Blackhole blackhole) {
        digestState.digest.add(benchmarkState.others);
        blackhole.consume(digestState.digest.size());
    }
}