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
public class FloatHistogramGetcompressedcounts_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public com.tdunning.math.stats.FloatHistogram histogram;
        public double min;
        public double max;
        public double binsPerDecade;
        public double startValue;
        public double multiplier;

        @Setup(Level.Trial)
        public void setup() {
            min = 0.001d;
            max = 1000.0d;
            binsPerDecade = 50.0d;
            startValue = 0.0011d;
            multiplier = 1.0007d;
            histogram = new com.tdunning.math.stats.FloatHistogram(min, max, binsPerDecade);
            double value = startValue;
            for (int i = 0; i < itemCount; i++) {
                histogram.add(value);
                value *= multiplier;
                if (value >= max) {
                    value = startValue;
                }
            }
        }
    }

    @Benchmark
    public void getCompressedCounts(BenchmarkState state, Blackhole blackhole) {
        blackhole.consume(state.histogram.getCompressedCounts());
    }
}