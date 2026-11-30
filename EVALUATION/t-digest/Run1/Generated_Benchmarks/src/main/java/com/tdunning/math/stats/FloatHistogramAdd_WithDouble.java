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
public class FloatHistogramAdd_WithDouble {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"256", "1024"})
        public int itemCount;

        @Param({"1.0E-3", "1.0E-2"})
        public double min;

        @Param({"1000.0", "10000.0"})
        public double max;

        @Param({"50.0", "100.0"})
        public double binsPerDecade;

        public com.tdunning.math.stats.FloatHistogram histogram;
        public double[] values;
        public int index;

        @Setup(Level.Trial)
        public void setupTrial() {
            histogram = new com.tdunning.math.stats.FloatHistogram(min, max, binsPerDecade);
            values = new double[itemCount];
            double ratio = Math.pow(max / min, 1.0d / (itemCount + 1.0d));
            double current = min * 1.1d;
            for (int i = 0; i < itemCount; i++) {
                values[i] = current;
                current *= ratio;
                if (current >= max) {
                    current = min * (1.1d + (i % 7) * 0.01d);
                }
            }
            index = 0;
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            histogram = new com.tdunning.math.stats.FloatHistogram(min, max, binsPerDecade);
            index = 0;
        }
    }

    @Benchmark
    public void add(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        double[] localValues = state.values;
        com.tdunning.math.stats.FloatHistogram localHistogram = state.histogram;
        int localIndex = state.index;
        int localItemCount = state.itemCount;

        blackhole.consume(localValues);
        blackhole.consume(localHistogram);
        blackhole.consume(localIndex);
        blackhole.consume(localItemCount);

        for (int i = 0; i < localItemCount; i++) {
            double value = localValues[localIndex];
            blackhole.consume(value);
            localHistogram.add(value);
            localIndex++;
            if (localIndex == localValues.length) {
                localIndex = 0;
            }
        }

        state.index = localIndex;
        blackhole.consume(state.index);
        blackhole.consume(localHistogram);
    }
}