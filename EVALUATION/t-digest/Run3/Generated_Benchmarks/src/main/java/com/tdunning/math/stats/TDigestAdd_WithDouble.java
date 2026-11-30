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
public class TDigestAdd_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        //@Param({"100", "1000"})
        @Param({"100"})

        public int itemCount;

        //@Param({"50.0", "100.0"})
        @Param({"50.0"})
        public double compression;

        public com.tdunning.math.stats.TDigest digest;
        public double[] values;
        public int index;

        @Setup(Level.Iteration)
        public void setUp() {
            digest = com.tdunning.math.stats.TDigest.createDigest(compression);
            values = new double[itemCount];
            java.util.Random random = new java.util.Random(123456789L);
            for (int i = 0; i < itemCount; i++) {
                values[i] = random.nextDouble() * 1000000.0 + i * 0.001;
            }
            index = 0;
        }
    }

    @Benchmark
    public void add(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            state.digest.add(state.values[state.index]);
            state.index++;
            if (state.index == state.values.length) {
                state.index = 0;
            }
        }
        blackhole.consume(state.digest.size());
    }
}