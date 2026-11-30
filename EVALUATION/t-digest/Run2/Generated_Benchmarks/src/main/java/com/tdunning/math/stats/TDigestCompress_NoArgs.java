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
public class TDigestCompress_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        public com.tdunning.math.stats.TDigest digest;
        public double valueBase;
        public int weightBase;

        @Setup(Level.Invocation)
        public void setup() {
            digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            valueBase = compression * 0.01d + itemCount * 0.001d;
            weightBase = 1;
            for (int i = 0; i < itemCount; i++) {
                digest.add(valueBase + ((i * 17) % 101) + (i * 0.125d), weightBase + (i & 3));
            }
        }
    }

    @Benchmark
    public void compress(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.digest.compress();
        blackhole.consume(state.digest.centroidCount());
        blackhole.consume(state.digest.size());
    }
}