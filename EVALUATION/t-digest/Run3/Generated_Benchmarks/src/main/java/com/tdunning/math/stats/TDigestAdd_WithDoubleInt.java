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
public class TDigestAdd_WithDoubleInt {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public com.tdunning.math.stats.TDigest digest;
        public double[] values;
        public int[] weights;
        public int index;
        public int witness;

        @Setup(Level.Trial)
        public void setupTrial() {
            values = new double[Math.max(itemCount, 1)];
            weights = new int[Math.max(itemCount, 1)];
            for (int i = 0; i < itemCount; i++) {
                values[i] = ((i * 17) % (itemCount + 31)) + 0.5d;
                weights[i] = 1 + (i % 7);
            }
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            index = 0;
            witness = 0;
        }
    }

    @Benchmark
    public void add(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            int current = state.index;
            state.digest.add(state.values[current], state.weights[current]);
            state.witness += state.weights[current];
            current++;
            if (current == state.itemCount) {
                current = 0;
            }
            state.index = current;
        }
        blackhole.consume(state.digest.centroidCount());
        blackhole.consume(state.witness);
    }
}