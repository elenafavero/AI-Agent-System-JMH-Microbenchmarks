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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class AbstractTDigestIsrecording_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        @Param({"true", "false"})
        public boolean recordAllData;

        public com.tdunning.math.stats.AbstractTDigest digest;
        public com.tdunning.math.stats.AbstractTDigest[] digests;

        @Setup(Level.Trial)
        public void setup() {
            digest = (com.tdunning.math.stats.AbstractTDigest) com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            if (recordAllData) {
                digest.recordAllData();
            }

            double value = compression * 0.01d + itemCount * 0.001d + (recordAllData ? 1.0d : 2.0d);
            double valueStep = 0.5d + compression * 0.0001d;
            for (int i = 0; i < itemCount; i++) {
                digest.add(value);
                value += valueStep;
            }

            digests = new com.tdunning.math.stats.AbstractTDigest[itemCount];
            double base = compression * 0.02d + (recordAllData ? 3.0d : 4.0d);
            for (int i = 0; i < itemCount; i++) {
                com.tdunning.math.stats.AbstractTDigest current =
                    (com.tdunning.math.stats.AbstractTDigest) com.tdunning.math.stats.TDigest.createMergingDigest(compression + (i & 1));
                if (((i & 1) == 0) == recordAllData) {
                    current.recordAllData();
                }
                current.add(base + i * valueStep);
                digests[i] = current;
            }
        }
    }

    @Benchmark
    public void isRecording(BenchmarkState state, Blackhole blackhole) {
        com.tdunning.math.stats.AbstractTDigest[] localDigests = state.digests;
        for (int i = 0; i < localDigests.length; i++) {
            blackhole.consume(localDigests[i].isRecording());
        }
    }
}