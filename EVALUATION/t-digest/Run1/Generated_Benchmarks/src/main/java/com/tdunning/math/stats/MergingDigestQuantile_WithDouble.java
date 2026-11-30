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
public class MergingDigestQuantile_WithDouble {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        @Param({"0.01", "0.5", "0.99"})
        public double q;

        public com.tdunning.math.stats.MergingDigest digest;
        public double[] values;

        @Setup(Level.Trial)
        public void setup() {
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            values = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                double value = ((i * 31.0) % (itemCount + 17.0)) + (i * 0.125);
                values[i] = value;
                digest.add(value);
            }
        }
    }

    @Benchmark
    public void quantile(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.digest);
        blackhole.consume(state.values);
        blackhole.consume(state.q);
        double result = state.digest.quantile(state.q);
        blackhole.consume(result);
    }
}