package com.tdunning.math.stats;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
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
public class CentroidCreateweighted_WithDoubleIntIterable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public double x;
        public int w;
        public java.lang.Iterable<? extends java.lang.Double> data;

        @Setup
        public void setup() {
            x = 123.456d + itemCount * 0.001d;
            w = 7 + (itemCount % 5);
            java.util.ArrayList<java.lang.Double> values = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                values.add(x + i * 0.5d);
            }
            data = values;
        }
    }

    @Benchmark
    public void createWeighted(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(com.tdunning.math.stats.Centroid.createWeighted(state.x, state.w, state.data));
    }
}