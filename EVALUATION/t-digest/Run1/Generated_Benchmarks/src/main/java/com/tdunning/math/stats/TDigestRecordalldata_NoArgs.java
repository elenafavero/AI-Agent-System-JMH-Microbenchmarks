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
public class TDigestRecordalldata_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public double[] values;
        public int[] weights;
        public int seed;

        @Setup(Level.Trial)
        public void setup() {
            values = new double[itemCount];
            weights = new int[itemCount];
            seed = 12345;
            int x = seed;
            for (int i = 0; i < itemCount; i++) {
                x = x * 1664525 + 1013904223;
                values[i] = ((x >>> 1) % 100000) / 100.0 + (i % 17) * 0.01;
                weights[i] = (Math.abs(x) % 5) + 1;
            }
            seed = x;
        }
    }

    @Benchmark
    public void recordAllData(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.TDigest digest = com.tdunning.math.stats.TDigest.createDigest(state.compression);
        blackhole.consume(digest);
        for (int i = 0; i < state.itemCount; i++) {
            digest.add(state.values[i], state.weights[i]);
        }
        blackhole.consume(digest.size());
        com.tdunning.math.stats.TDigest result = digest.recordAllData();
        blackhole.consume(result);
        blackhole.consume(result.size());
        blackhole.consume(result.centroidCount());
        blackhole.consume(result.getMin());
        blackhole.consume(result.getMax());
    }
}