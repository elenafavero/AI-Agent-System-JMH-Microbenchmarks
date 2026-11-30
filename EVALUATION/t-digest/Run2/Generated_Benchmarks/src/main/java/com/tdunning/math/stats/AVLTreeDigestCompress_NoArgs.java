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
public class AVLTreeDigestCompress_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        //@Param({"100", "1000"})
        @Param({"100"})
        public int itemCount;

        //@Param({"50.0", "200.0"})
        @Param({"50.0"})
        public double compression;

        public double[] values;
        public double seed;

        @Setup(Level.Trial)
        public void setUpTrial() {
            seed = compression * 0.01d + itemCount * 0.001d;
            values = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = ((i * 0.6180339887498949d) + seed) % 1.0d;
            }
        }
    }

    @Benchmark
    public void compress(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.AVLTreeDigest digest = new com.tdunning.math.stats.AVLTreeDigest(state.compression);
        for (int i = 0; i < state.itemCount; i++) {
            digest.add(state.values[i], 1);
        }
        digest.compress();
        blackhole.consume(digest.centroidCount());
        blackhole.consume(digest);
    }
}