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
public class AbstractTDigestAdd_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "100.0"})
        public double compression;

        public double[] values;
        public int startIndex;

        @Setup(Level.Trial)
        public void setup() {
            values = new double[itemCount];
            double seed = compression;
            for (int i = 0; i < itemCount; i++) {
                seed = seed * 1.000001d + 0.6180339887498949d;
                values[i] = seed + i * 0.5d;
            }
            startIndex = 0;
        }

        @Setup(Level.Invocation)
        public void advance() {
            startIndex++;
            if (startIndex == values.length) {
                startIndex = 0;
            }
        }
    }

    @Benchmark
    public void add(BenchmarkState state, Blackhole blackhole) {
        com.tdunning.math.stats.AbstractTDigest digest =
                (com.tdunning.math.stats.AbstractTDigest) com.tdunning.math.stats.TDigest.createMergingDigest(state.compression);
        int index = state.startIndex;
        for (int i = 0; i < state.itemCount; i++) {
            digest.add(state.values[index]);
            index++;
            if (index == state.values.length) {
                index = 0;
            }
        }
        blackhole.consume(digest.size());
    }
}