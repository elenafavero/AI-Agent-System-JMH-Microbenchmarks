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
public class AbstractTDigestRecordalldata_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public double[] values;

        @Setup(Level.Iteration)
        public void setup() {
            values = new double[itemCount];
            java.util.Random random = new java.util.Random(12345L + itemCount);
            for (int i = 0; i < itemCount; i++) {
                values[i] = random.nextDouble() * (compression + itemCount);
            }
        }
    }

    @Benchmark
    public void recordAllData(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.TDigest digest = com.tdunning.math.stats.TDigest.createDigest(state.compression);
        for (int i = 0; i < state.itemCount; i++) {
            digest.add(state.values[i]);
        }
        com.tdunning.math.stats.TDigest result = digest.recordAllData();
        blackhole.consume(result);
        blackhole.consume(result.centroidCount());
        blackhole.consume(result.size());
    }
}