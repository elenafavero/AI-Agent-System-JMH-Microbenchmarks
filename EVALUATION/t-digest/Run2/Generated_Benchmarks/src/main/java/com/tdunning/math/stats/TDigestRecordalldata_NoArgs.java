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

        public com.tdunning.math.stats.TDigest digest;
        public double[] values;
        public int witness;

        @Setup(Level.Trial)
        public void setup() {
            values = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = (i * 0.5d) + ((i % 7) * 0.01d);
            }
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            digest = com.tdunning.math.stats.TDigest.createDigest(compression);
            for (int i = 0; i < itemCount; i++) {
                digest.add(values[i]);
            }
        }
    }

    @Benchmark
    public void recordAllData(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.TDigest result = state.digest.recordAllData();
        state.witness = result.centroidCount();
        blackhole.consume(result);
        blackhole.consume(state.witness);
    }
}