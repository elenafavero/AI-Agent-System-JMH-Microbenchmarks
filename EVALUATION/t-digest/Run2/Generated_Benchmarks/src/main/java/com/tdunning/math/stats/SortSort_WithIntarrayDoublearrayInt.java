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
        @Param({"128", "1024", "8192"})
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
            seed = 123456789L;
        }

        @Setup(Level.Invocation)
        public void prepareValues() {
            long x = seed;
            for (int i = 0; i < n; i++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                values[i] = ((x >>> 11) * 0x1.0p-53) + (i & 15) * 1.0e-9;
            }
            seed = x;
        }
    }

    @Benchmark
    public void benchmarkSort(BenchmarkState state, Blackhole blackhole) {
        Sort.sort(state.order, state.values, state.n);
        blackhole.consume(state.order[0]);
        blackhole.consume(state.order[state.n - 1]);
    }
}