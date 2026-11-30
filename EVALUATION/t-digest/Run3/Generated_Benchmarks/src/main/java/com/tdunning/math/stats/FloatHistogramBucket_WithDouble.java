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
        @Param({"32", "1024"})
        public int itemCount;

        @Param({"0.001", "0.01"})
        public double min;

        @Param({"100.0", "1000.0"})
        public double max;

        @Param({"20.0", "50.0"})
        public double binsPerDecade;

        public com.tdunning.math.stats.FloatHistogram histogram;
        public double[] values;

        @Setup
        public void setup() {
            histogram = new com.tdunning.math.stats.FloatHistogram(min, max, binsPerDecade);
            values = new double[itemCount];
            double range = max - min;
            double step = range / (itemCount + 1.0);
            for (int i = 0; i < itemCount; i++) {
                values[i] = min + step * (i + 1);
            }
        }
    }

    @Benchmark
    public void bucket(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.histogram.bucket(state.values[i]));
        }
    }
}