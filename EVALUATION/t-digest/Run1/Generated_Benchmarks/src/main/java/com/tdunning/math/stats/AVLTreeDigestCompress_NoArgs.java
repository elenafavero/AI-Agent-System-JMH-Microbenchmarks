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
public class AVLTreeDigestCompress_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000", "10000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public double[] values;
        public int[] weights;
        public com.tdunning.math.stats.AVLTreeDigest digest;
        public double seedOffset;

        @Setup(Level.Trial)
        public void setupTrial() {
            values = new double[itemCount];
            weights = new int[itemCount];
            java.util.Random random = new java.util.Random(12345L + itemCount);
            seedOffset = random.nextDouble();

            for (int i = 0; i < itemCount; i++) {
                values[i] = random.nextDouble() + i * 0.001d + seedOffset;
                weights[i] = 1;
            }
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
            for (int i = 0; i < itemCount; i++) {
                digest.add(values[i], weights[i]);
            }
        }
    }

    @Benchmark
    public void benchmarkCompress(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.AVLTreeDigest digest = state.digest;
        blackhole.consume(digest);
        blackhole.consume(digest.centroidCount());
        blackhole.consume(digest.size());
        blackhole.consume(digest.getMin());
        blackhole.consume(digest.getMax());

        digest.compress();

        blackhole.consume(digest);
        blackhole.consume(digest.centroidCount());
        blackhole.consume(digest.size());
        blackhole.consume(digest.getMin());
        blackhole.consume(digest.getMax());
    }
}