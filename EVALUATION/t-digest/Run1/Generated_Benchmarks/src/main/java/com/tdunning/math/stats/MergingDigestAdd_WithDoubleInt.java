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
public class MergingDigestAdd_WithDoubleInt {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"100.0", "200.0"})
        public double compression;

        public com.tdunning.math.stats.MergingDigest digest;
        public double[] values;
        public int[] weights;
        public int index;

        @Setup(Level.Iteration)
        public void setup() {
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            values = new double[itemCount];
            weights = new int[itemCount];
            index = 0;
            for (int i = 0; i < itemCount; i++) {
                values[i] = ((i * 1.618033988749895d) + compression) / (itemCount + 1.0d);
                weights[i] = 1 + (i % 7);
            }
        }
    }

    @Benchmark
    public void add(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.MergingDigest digest = state.digest;
        blackhole.consume(digest);
        for (int i = 0; i < state.itemCount; i++) {
            int currentIndex = state.index;
            double x = state.values[currentIndex];
            int w = state.weights[currentIndex];
            blackhole.consume(x);
            blackhole.consume(w);
            digest.add(x, w);
            blackhole.consume(digest);
            currentIndex++;
            if (currentIndex == state.itemCount) {
                currentIndex = 0;
            }
            state.index = currentIndex;
        }
        blackhole.consume(digest.size());
        blackhole.consume(digest.centroidCount());
    }
}