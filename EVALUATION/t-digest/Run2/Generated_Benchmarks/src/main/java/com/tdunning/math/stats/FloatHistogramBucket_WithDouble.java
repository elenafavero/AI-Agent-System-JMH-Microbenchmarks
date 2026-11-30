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
public class FloatHistogramBucket_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"0.001", "0.01"})
        public double min;

        @Param({"100.0", "1000.0"})
        public double max;

        @Param({"50.0", "200.0"})
        public double binsPerDecade;

        public com.tdunning.math.stats.FloatHistogram histogram;
        public double[] values;
        public int index;

        @Setup(Level.Trial)
        public void setup() {
            histogram = new com.tdunning.math.stats.FloatHistogram(min, max, binsPerDecade);
            values = new double[itemCount];
            double lower = min * 0.5d;
            double upper = max * 1.5d;
            double span = upper - lower;
            for (int i = 0; i < itemCount; i++) {
                double fraction = (((double) i) + 0.5d) / (double) itemCount;
                values[i] = lower + (span * fraction);
            }
            index = 0;
        }
    }

    @Benchmark
    public void bucket(BenchmarkState state, Blackhole blackhole) {
        int localIndex = state.index;
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.histogram.bucket(state.values[localIndex]));
            localIndex++;
            if (localIndex == state.values.length) {
                localIndex = 0;
            }
        }
        state.index = localIndex;
    }
}