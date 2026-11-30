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
        public double minInput;
        public double maxInput;
        public double interiorBase;

        @Setup(Level.Trial)
        public void setup() {
            histogram = new com.tdunning.math.stats.FloatHistogram(min, max, binsPerDecade);
            values = new double[itemCount];
            minInput = min * 0.5d;
            maxInput = max * 1.5d;
            interiorBase = min * 2.0d;
            double ratio = Math.pow(max / interiorBase, 1.0d / (double) itemCount);
            double current = interiorBase;
            for (int i = 0; i < itemCount; i++) {
                values[i] = current;
                current *= ratio;
            }
        }
    }

    @Benchmark
    public void bucket(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        for (int i = 0; i < state.itemCount; i++) {
            double x = state.values[i];
            blackhole.consume(x);
            int result = state.histogram.bucket(x);
            blackhole.consume(result);
        }

        double low = state.minInput;
        blackhole.consume(low);
        int lowResult = state.histogram.bucket(low);
        blackhole.consume(lowResult);

        double high = state.maxInput;
        blackhole.consume(high);
        int highResult = state.histogram.bucket(high);
        blackhole.consume(highResult);
    }
}