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
public class MergingDigestCompression_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"50", "200"})
        public double compressionValue;

        @Param({"1000", "10000"})
        public int itemCount;

        public double[] values;

        @Setup(Level.Iteration)
        public void setup() {
            values = new double[itemCount];
            double base = compressionValue * 0.5;
            for (int i = 0; i < itemCount; i++) {
                values[i] = base + (i % 1024) + ((i * 31) % 17) * 0.01;
            }
        }
    }

    @Benchmark
    public void compression(BenchmarkState state, Blackhole blackhole) {
        com.tdunning.math.stats.MergingDigest digest =
                new com.tdunning.math.stats.MergingDigest(state.compressionValue);
        for (int i = 0; i < state.itemCount; i++) {
            digest.add(state.values[i]);
        }
        digest.compress();
        blackhole.consume(digest.centroidCount());
        blackhole.consume(digest.size());
        blackhole.consume(digest.quantile(0.5));
    }
}