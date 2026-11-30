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
public class SortSort_WithIntarrayDoublearrayInt {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000", "10000"})
        public int itemCount;

        public int n;
        public int[] order;
        public double[] values;
        public long seed;

        @Setup(Level.Trial)
        public void setup() {
            n = itemCount;
            order = new int[n];
            values = new double[n];
            seed = 123456789L + itemCount;
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            long s = seed;
            for (int i = 0; i < n; i++) {
                s = s * 6364136223846793005L + 1442695040888963407L;
                long bits = s >>> 11;
                values[i] = (bits & ((1L << 53) - 1)) / (double) (1L << 53);
                order[i] = -1;
            }
            seed = s;
        }
    }

    @Benchmark
    public void benchmarkSort(BenchmarkState state, Blackhole blackhole) {
        Sort.sort(state.order, state.values, state.n);
        for (int i = 0; i < state.n; i++) {
            blackhole.consume(state.order[i]);
            blackhole.consume(state.values[state.order[i]]);
        }
    }
}