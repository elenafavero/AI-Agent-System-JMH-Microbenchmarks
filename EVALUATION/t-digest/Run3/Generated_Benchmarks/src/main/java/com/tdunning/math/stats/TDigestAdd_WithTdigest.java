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
public class TDigestAdd_WithTdigest {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        public double compression;
        public double seedOffset;
        public com.tdunning.math.stats.TDigest source;
        public com.tdunning.math.stats.TDigest[] others;

        @Setup(Level.Trial)
        public void setup() {
            compression = 100.0;
            seedOffset = 0.123456789d;
            others = new com.tdunning.math.stats.TDigest[itemCount];
            for (int i = 0; i < itemCount; i++) {
                com.tdunning.math.stats.TDigest other = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
                double base = i + seedOffset;
                other.add(base);
                other.add(base + 0.25d);
                other.add(base + 0.5d);
                other.add(base + 0.75d);
                others[i] = other;
            }
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            source = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            for (int i = 0; i < itemCount; i++) {
                source.add((i * 0.5d) + seedOffset);
            }
        }
    }

    @Benchmark
    public void add(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            state.source.add(state.others[i]);
        }
        blackhole.consume(state.source.size());
    }
}