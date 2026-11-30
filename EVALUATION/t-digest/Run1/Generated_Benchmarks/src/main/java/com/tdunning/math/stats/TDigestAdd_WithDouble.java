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

        @Param({"50.0", "100.0"})
        public double compression;

        public com.tdunning.math.stats.TDigest digest;
        public double[] values;
        public int index;
        public double checksum;

        @Setup(Level.Iteration)
        public void setup() {
            digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            values = new double[itemCount];
            index = 0;
            checksum = 0.0;
            double seed = compression * 0.01 + itemCount * 0.001;
            for (int i = 0; i < itemCount; i++) {
                double value = Math.sin(seed + i * 0.013) * 1000.0 + i * 0.5 + 1.0;
                values[i] = value;
                checksum += value;
            }
        }
    }

    @Benchmark
    public void add(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            double value = state.values[state.index];
            state.digest.add(value);
            blackhole.consume(value);
            state.index++;
            if (state.index == state.values.length) {
                state.index = 0;
            }
        }
        blackhole.consume(state.digest);
        blackhole.consume(state.checksum);
    }
}