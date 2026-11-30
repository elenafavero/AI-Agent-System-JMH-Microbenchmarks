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
public class FloatHistogramGetbounds_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        @Param({"0.001", "0.01"})
        public double min;

        @Param({"10.0", "1000.0"})
        public double max;

        @Param({"20.0", "50.0"})
        public double binsPerDecade;

        public com.tdunning.math.stats.FloatHistogram histogram;
        public double step;
        public double value;

        @Setup(Level.Trial)
        public void setup() {
            histogram = new com.tdunning.math.stats.FloatHistogram(min, max, binsPerDecade);
            step = (max - min) / (itemCount + 1.0);
            value = min + step;
            for (int i = 0; i < itemCount; i++) {
                histogram.add(value);
                value += step;
            }
        }
    }

    @Benchmark
    public void getBounds(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        double[] bounds = state.histogram.getBounds();
        blackhole.consume(bounds);
        for (double bound : bounds) {
            blackhole.consume(bound);
        }
    }
}