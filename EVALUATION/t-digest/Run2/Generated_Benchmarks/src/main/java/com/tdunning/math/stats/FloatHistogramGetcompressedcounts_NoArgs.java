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
public class FloatHistogramGetcompressedcounts_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        public com.tdunning.math.stats.FloatHistogram histogram;
        public double min;
        public double max;
        public double binsPerDecade;
        public java.util.Random random;

        @Setup(Level.Trial)
        public void setUp() {
            min = 0.001d;
            max = 1000.0d;
            binsPerDecade = 50.0d;
            random = new java.util.Random(12345L);
            histogram = new com.tdunning.math.stats.FloatHistogram(min, max, binsPerDecade);
            double range = max - min;
            for (int i = 0; i < itemCount; i++) {
                double value = min + random.nextDouble() * range;
                histogram.add(value);
            }
        }
    }

    @Benchmark
    public void getCompressedCounts(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.histogram.getCompressedCounts());
    }
}