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
public class TDigestCreatemergingdigest_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10.0", "100.0", "1000.0"})
        public double compression;

        @Param({"10", "1000"})
        public int itemCount;

        public double[] compressionValues;

        @Setup(Level.Trial)
        public void setup() {
            compressionValues = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                compressionValues[i] = compression + (i % 7) * 0.125;
            }
        }
    }

    @Benchmark
    public void createMergingDigest(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            com.tdunning.math.stats.TDigest digest = com.tdunning.math.stats.TDigest.createMergingDigest(state.compressionValues[i]);
            blackhole.consume(digest);
        }
    }
}