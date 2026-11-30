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
public class AVLTreeDigestQuantile_WithDouble {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        @Param({"0.01", "0.5", "0.99"})
        public double q;

        public com.tdunning.math.stats.AVLTreeDigest digest;
        public double[] values;
        public int[] weights;

        @Setup(Level.Trial)
        public void setup() {
            values = new double[itemCount];
            weights = new int[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = ((i % 17) * 0.25) + ((i % 31) * 1.5) + (i * 0.01);
                weights[i] = (i % 5) + 1;
            }
        }

        @Setup(Level.Invocation)
        public void setupDigest() {
            digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
            for (int i = 0; i < itemCount; i++) {
                digest.add(values[i], weights[i]);
            }
        }
    }

    @Benchmark
    public void quantile(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        double result = state.digest.quantile(state.q);
        blackhole.consume(result);
    }
}