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
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "100.0"})
        public double compression;

        public com.tdunning.math.stats.TDigest digest;
        public double[] values;
        public int weight;

        @Setup(Level.Trial)
        public void setupTrial() {
            this.values = new double[this.itemCount];
            this.weight = 1;
            for (int i = 0; i < this.values.length; i++) {
                this.values[i] = ((i + 1) * 0.125d) + ((i % 17) * 0.75d);
            }
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            this.digest = com.tdunning.math.stats.TDigest.createMergingDigest(this.compression);
            for (int i = 0; i < this.values.length; i++) {
                this.digest.add(this.values[i], this.weight);
            }
            this.digest.compress();
        }
    }

    @Benchmark
    public void recordAllData(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.TDigest result = state.digest.recordAllData();
        blackhole.consume(state.digest);
        blackhole.consume(result);
        blackhole.consume(state.digest.centroidCount());
        blackhole.consume(state.digest.size());
    }
}