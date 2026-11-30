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
public class TDigestAdd_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        public double compression;
        public double[] values;
        public int index;
        public com.tdunning.math.stats.TDigest digest;

        @Setup(Level.Trial)
        public void setupTrial() {
            compression = 100.0d;
            values = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = ((i * 17) % 1000) / 10.0d + 0.123d;
            }
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            digest = com.tdunning.math.stats.TDigest.createDigest(compression);
            index = 0;
        }
    }

    @Benchmark
    public long add(BenchmarkState state) {
        for (int i = 0; i < state.itemCount; i++) {
            state.digest.add(state.values[state.index]);
            state.index++;
            if (state.index == state.values.length) {
                state.index = 0;
            }
        }
        return state.digest.size();
    }
}