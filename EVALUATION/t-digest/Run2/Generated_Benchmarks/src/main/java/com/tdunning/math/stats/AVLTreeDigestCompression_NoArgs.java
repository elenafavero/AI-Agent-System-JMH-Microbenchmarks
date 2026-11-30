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
public class AVLTreeDigestCompression_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"50.0", "100.0", "200.0"})
        public double compression;

        @Param({"10", "1000", "10000"})
        public int itemCount;

        public double[] values;
        public int[] weights;
        public double valueOffset;
        public double valueScale;

        @Setup(Level.Trial)
        public void setup() {
            values = new double[itemCount];
            weights = new int[itemCount];
            valueOffset = compression / 10.0;
            valueScale = 1.0 / (compression + 1.0);
            for (int i = 0; i < itemCount; i++) {
                values[i] = valueOffset + (i * valueScale) + ((i & 15) * 0.03125);
                weights[i] = 1 + (i % 4);
            }
        }
    }

    @Benchmark
    public void compression(BenchmarkState state, Blackhole blackhole) {
        com.tdunning.math.stats.AVLTreeDigest digest = new com.tdunning.math.stats.AVLTreeDigest(state.compression);
        for (int i = 0; i < state.itemCount; i++) {
            digest.add(state.values[i], state.weights[i]);
        }
        blackhole.consume(digest.compression());
        blackhole.consume(digest.centroidCount());
        blackhole.consume(digest.size());
    }
}