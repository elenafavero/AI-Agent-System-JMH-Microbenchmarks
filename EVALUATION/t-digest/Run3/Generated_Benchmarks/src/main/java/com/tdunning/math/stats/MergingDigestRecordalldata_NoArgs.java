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
public class MergingDigestRecordalldata_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"100.0", "500.0"})
        public double compression;

        public double[] values;

        @Setup(Level.Trial)
        public void setup() {
            values = new double[itemCount];
            double baseValue = compression * 0.01d;
            double step = 0.5d + (compression * 0.0001d);
            for (int i = 0; i < itemCount; i++) {
                values[i] = baseValue + i * step;
            }
        }
    }

    @Benchmark
    public void recordAllData(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.MergingDigest digest = new com.tdunning.math.stats.MergingDigest(state.compression);
        for (int i = 0; i < state.values.length; i++) {
            digest.add(state.values[i]);
        }
        com.tdunning.math.stats.TDigest result = digest.recordAllData();
        blackhole.consume(result);
        blackhole.consume(digest.centroidCount());
    }
}