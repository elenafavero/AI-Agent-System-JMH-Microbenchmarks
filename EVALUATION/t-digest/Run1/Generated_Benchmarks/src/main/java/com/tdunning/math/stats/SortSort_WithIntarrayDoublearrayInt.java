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
public class SortSort_WithIntarrayDoublearrayInt {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "128", "1024", "16384"})
        public int itemCount;

        @Param({"random", "sorted", "reversed", "duplicates"})
        public String pattern;

        public int[] order;
        public double[] values;
        public int n;
        public int batchIndex;

        @Setup(Level.Iteration)
        public void setup() {
            this.n = itemCount;
            this.order = new int[n];
            this.values = new double[n];
            this.batchIndex = 0;
            fillValues();
        }

        private void fillValues() {
            if ("sorted".equals(pattern)) {
                for (int i = 0; i < n; i++) {
                    values[i] = i + (i % 7) * 0.000001d;
                }
            } else if ("reversed".equals(pattern)) {
                for (int i = 0; i < n; i++) {
                    values[i] = (n - i) + (i % 7) * 0.000001d;
                }
            } else if ("duplicates".equals(pattern)) {
                for (int i = 0; i < n; i++) {
                    values[i] = (i % 16);
                }
            } else {
                long seed = 0x9E3779B97F4A7C15L + n;
                for (int i = 0; i < n; i++) {
                    seed = seed * 6364136223846793005L + 1442695040888963407L;
                    values[i] = ((seed >>> 11) & ((1L << 53) - 1)) / (double) (1L << 53);
                }
            }
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.values[state.batchIndex] += 1.0d / (state.n + state.batchIndex + 1.0d);
        state.batchIndex++;
        if (state.batchIndex == state.n) {
            state.batchIndex = 0;
        }

        Sort.sort(state.order, state.values, state.n);

        double previous = state.values[state.order[0]];
        blackhole.consume(previous);
        blackhole.consume(state.order[0]);

        for (int i = 1; i < state.n; i++) {
            int currentIndex = state.order[i];
            double current = state.values[currentIndex];
            blackhole.consume(currentIndex);
            blackhole.consume(current);
            blackhole.consume(previous <= current);
            previous = current;
        }

        blackhole.consume(state.order);
        blackhole.consume(state.values);
        blackhole.consume(state.n);
        blackhole.consume(state.order[state.n - 1]);
        blackhole.consume(state.values[state.order[state.n - 1]]);
    }
}