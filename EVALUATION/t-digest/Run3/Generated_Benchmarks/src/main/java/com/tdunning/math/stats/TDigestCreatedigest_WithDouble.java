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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class TDigestCreatedigest_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100.0", "1000.0"})
        public double compression;

        @Param({"10", "100"})
        public int itemCount;

        public double[] compressionValues;

        @Setup
        public void setup() {
            compressionValues = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                compressionValues[i] = compression + i;
            }
        }
    }

    @Benchmark
    public void createDigest(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            com.tdunning.math.stats.TDigest digest = com.tdunning.math.stats.TDigest.createDigest(state.compressionValues[i]);
            blackhole.consume(digest);
        }
    }
}