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
public class TDigestAdd_WithDoubleInt {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"256", "1024"})
        public int itemCount;

        @Param({"50.0", "100.0"})
        public double compression;

        public com.tdunning.math.stats.TDigest digest;
        public double[] values;
        public int[] weights;
        public int index;

        @Setup(Level.Trial)
        public void setup() {
            digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            values = new double[itemCount];
            weights = new int[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = ((i * 1103515245L + 12345L) & 0x7fffffffL) / 1024.0;
                weights[i] = (i % 7) + 1;
            }
            index = 0;
        }

        @Setup(Level.Iteration)
        public void resetDigest() {
            digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            index = 0;
        }
    }

    @Benchmark
    public void add(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            state.digest.add(state.values[state.index], state.weights[state.index]);
            state.index++;
            if (state.index == state.itemCount) {
                state.index = 0;
            }
        }
        blackhole.consume(state.digest.size());
    }
}