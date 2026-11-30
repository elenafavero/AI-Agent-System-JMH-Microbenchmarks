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
public class AbstractTDigestAdd_WithTdigest {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public double compression;
        public com.tdunning.math.stats.TDigest[] sources;
        public int index;

        @Setup(Level.Trial)
        public void setup() {
            compression = 100.0d;
            sources = new com.tdunning.math.stats.TDigest[itemCount];
            java.util.Random random = new java.util.Random(123456789L);
            for (int i = 0; i < itemCount; i++) {
                com.tdunning.math.stats.TDigest source = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
                int valuesPerDigest = 32;
                for (int j = 0; j < valuesPerDigest; j++) {
                    source.add(random.nextDouble() * 10000.0d + i * 0.01d + j * 0.001d);
                }
                sources[i] = source;
            }
            index = 0;
        }
    }

    @Benchmark
    public void add(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.TDigest target = com.tdunning.math.stats.TDigest.createMergingDigest(state.compression);
        for (int i = 0; i < state.itemCount; i++) {
            com.tdunning.math.stats.TDigest source = state.sources[(state.index + i) % state.sources.length];
            target.add(source);
        }
        state.index++;
        blackhole.consume(target.centroids().size());
    }
}