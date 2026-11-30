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
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class SortSort_WithIntarrayDoublearray {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        public int[] baseOrder;
        public double[] baseValues;
        public int[] order;
        public double[] values;
        public int seed;

        @Setup(Level.Trial)
        public void setUpTrial() {
            baseOrder = new int[itemCount];
            baseValues = new double[itemCount];
            seed = 12345 + itemCount;
            for (int i = 0; i < itemCount; i++) {
                seed = seed * 1664525 + 1013904223;
                baseValues[i] = ((seed >>> 1) % 100000) / 100.0 + (i % 7) * 0.01;
                baseOrder[i] = i;
            }
            order = new int[itemCount];
            values = new double[itemCount];
        }

        @Setup(Level.Invocation)
        public void setUpInvocation() {
            java.lang.System.arraycopy(baseOrder, 0, order, 0, itemCount);
            java.lang.System.arraycopy(baseValues, 0, values, 0, itemCount);
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, Blackhole blackhole) {
        Sort.sort(state.order, state.values);
        blackhole.consume(state.order[0]);
        blackhole.consume(state.order[state.itemCount - 1]);
        blackhole.consume(state.values[state.order[0]]);
        blackhole.consume(state.values[state.order[state.itemCount - 1]]);
    }
}