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
        @Param({"10", "100"})
        public int itemCount;

        @Param({"8", "32"})
        public int digestCount;

        public double compression;
        public com.tdunning.math.stats.TDigest target;
        public java.util.List<com.tdunning.math.stats.TDigest> others;

        @Setup(Level.Trial)
        public void setupTrial() {
            compression = 100.0d;
            others = new java.util.ArrayList<com.tdunning.math.stats.TDigest>(digestCount);
            for (int i = 0; i < digestCount; i++) {
                com.tdunning.math.stats.TDigest digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
                double base = i * 1000.0d;
                for (int j = 0; j < itemCount; j++) {
                    digest.add(base + j + 0.5d);
                }
                others.add(digest);
            }
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            target = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            for (int i = 0; i < itemCount; i++) {
                target.add(i + 0.25d);
            }
        }
    }

    @Benchmark
    public long add(BenchmarkState state) {
        state.target.add(state.others);
        return state.target.size();
    }
}