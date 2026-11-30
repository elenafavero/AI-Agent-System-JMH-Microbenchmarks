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
public class MergingDigestSize_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public double compression;
        public com.tdunning.math.stats.MergingDigest digest;
        public double valueBase;

        @Setup(Level.Trial)
        public void setup() {
            compression = 100.0d;
            valueBase = 0.5d;
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            for (int i = 0; i < itemCount; i++) {
                digest.add(valueBase + i);
            }
        }
    }

    @Benchmark
    public void size(BenchmarkState state, Blackhole blackhole) {
        blackhole.consume(state.digest.size());
    }
}