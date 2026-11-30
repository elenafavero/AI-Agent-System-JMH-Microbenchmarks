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
public class FloatHistogramGetbounds_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"50", "200"})
        public int binsPerDecade;

        public com.tdunning.math.stats.FloatHistogram histogram;
        public double min;
        public double max;

        @Setup(Level.Trial)
        public void setup() {
            min = 0.001d;
            max = itemCount <= 10 ? 100.0d : 1000000.0d;
            histogram = new com.tdunning.math.stats.FloatHistogram(min, max, binsPerDecade);
            double ratio = Math.pow(max / min, 1.0d / itemCount);
            double value = min;
            for (int i = 0; i < itemCount; i++) {
                histogram.add(value);
                value *= ratio;
            }
        }
    }

    @Benchmark
    public void getBounds(BenchmarkState state, Blackhole blackhole) {
        blackhole.consume(state.histogram.getBounds());
    }
}