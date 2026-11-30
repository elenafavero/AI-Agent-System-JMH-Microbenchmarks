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
        @Param({"100", "1000", "10000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public double[] values;

        @Setup(Level.Trial)
        public void setupValues() {
            this.values = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                this.values[i] = ((i * 17) % 1000) + 0.5d + (i % 7) * 0.01d;
            }
        }
    }

    @Benchmark
    public void recordAllData(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.AbstractTDigest digest =
                (com.tdunning.math.stats.AbstractTDigest) com.tdunning.math.stats.TDigest.createMergingDigest(state.compression);
        for (int i = 0; i < state.itemCount; i++) {
            digest.add(state.values[i]);
        }
        com.tdunning.math.stats.TDigest result = digest.recordAllData();
        blackhole.consume(result);
        blackhole.consume(digest.recordAllData);
    }
}