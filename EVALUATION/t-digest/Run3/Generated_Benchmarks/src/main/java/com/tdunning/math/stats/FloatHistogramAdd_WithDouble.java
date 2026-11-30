package com.tdunning.math.stats;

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
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class FloatHistogramAdd_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"256", "1024"})
        public int itemCount;

        public com.tdunning.math.stats.FloatHistogram histogram;
        public double[] values;
        public int index;
        public double min;
        public double max;
        public double binsPerDecade;

        @Setup
        public void setup() {
            min = 0.001d;
            max = 1000.0d;
            binsPerDecade = 50.0d;
            histogram = new com.tdunning.math.stats.FloatHistogram(min, max, binsPerDecade);
            values = new double[itemCount];
            double range = max - min;
            for (int i = 0; i < itemCount; i++) {
                values[i] = min + range * (i + 1.0d) / (itemCount + 1.0d);
            }
            index = 0;
        }
    }

    @Benchmark
    public void add(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            state.histogram.add(state.values[state.index]);
            state.index++;
            if (state.index == state.values.length) {
                state.index = 0;
            }
        }
        blackhole.consume(state.histogram.getCounts());
    }
}