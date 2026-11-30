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
public class MergingDigestCompress_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public double[] values;
        public double seed;

        @Setup(Level.Trial)
        public void setup() {
            values = new double[itemCount];
            seed = 0.123456789d;
            for (int i = 0; i < itemCount; i++) {
                seed = seed * 1.0000001d + 0.6180339887498949d;
                values[i] = ((i * 0.5d) + (seed % 1.0d)) * (compression / 50.0d);
            }
        }
    }

    @Benchmark
    public void compress(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.MergingDigest digest = new com.tdunning.math.stats.MergingDigest(state.compression);
        blackhole.consume(digest);
        double[] values = state.values;
        for (int i = 0; i < values.length; i++) {
            digest.add(values[i]);
        }
        digest.compress();
        blackhole.consume(digest);
    }
}