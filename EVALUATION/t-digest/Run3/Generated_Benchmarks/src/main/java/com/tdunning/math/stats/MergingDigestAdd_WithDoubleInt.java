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
public class MergingDigestAdd_WithDoubleInt {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public double compression;
        public int bufferSize;
        public int size;
        public int weightBase;
        public int weightMod;
        public int index;
        public double[] values;
        public com.tdunning.math.stats.MergingDigest digest;

        @Setup(Level.Trial)
        public void setupTrial() {
            compression = 100.0d;
            bufferSize = 1024;
            size = 512;
            weightBase = 1;
            weightMod = 7;
            values = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = ((i * 31.0d) + 7.0d) / (itemCount + 11.0d);
            }
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            digest = new com.tdunning.math.stats.MergingDigest(compression, bufferSize, size);
            index = 0;
        }
    }

    @Benchmark
    public void add(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            int current = state.index;
            state.digest.add(state.values[current], state.weightBase + (current % state.weightMod));
            current++;
            if (current >= state.values.length) {
                current = 0;
            }
            state.index = current;
        }
        blackhole.consume(state.digest.size());
    }
}