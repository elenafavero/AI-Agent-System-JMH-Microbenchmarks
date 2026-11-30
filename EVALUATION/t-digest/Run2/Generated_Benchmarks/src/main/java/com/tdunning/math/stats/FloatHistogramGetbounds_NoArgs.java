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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class FloatHistogramGetbounds_NoArgs {
    @Param({"10", "1000"})
    public int itemCount;

    @Param({"50", "200"})
    public int binsPerDecade;

    public double min;
    public double max;
    public com.tdunning.math.stats.FloatHistogram histogram;

    @Setup(Level.Trial)
    public void setup() {
        min = 0.001d;
        max = itemCount;
        histogram = new com.tdunning.math.stats.FloatHistogram(min, max, binsPerDecade);
        for (int i = 1; i <= itemCount; i++) {
            histogram.add((double) i);
        }
    }

    @Benchmark
    public void getBounds(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(histogram.getBounds());
    }
}