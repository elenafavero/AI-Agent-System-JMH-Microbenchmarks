package com.tdunning.math.stats;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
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
public class AVLTreeDigestQuantile_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "10000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        @Param({"0.01", "0.5", "0.99"})
        public double q;

        public com.tdunning.math.stats.AVLTreeDigest digest;
        public double[] values;
        public int weight;

        @Setup
        public void setup() {
            digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
            values = new double[itemCount];
            weight = 1;
            for (int i = 0; i < itemCount; i++) {
                values[i] = ((i * 0.61803398875d) % 997.0d) + ((i % 31) * 0.01d) + 1.0d;
                digest.add(values[i], weight);
            }
        }
    }

    @Benchmark
    public void quantile(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.digest.quantile(state.q));
    }
}