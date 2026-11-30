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
public class MergingDigestCompress_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000", "10000"})
        public int itemCount;

        @Param({"50.0", "200.0"})
        public double compression;

        @Param({"ascending", "descending", "shuffled"})
        public String order;

        public double[] values;
        public long shuffleSeed;
        public com.tdunning.math.stats.MergingDigest digest;

        @Setup(Level.Trial)
        public void setupValues() {
            values = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = ((i * 31) % (itemCount + 17)) + ((i % 7) * 0.125d);
            }

            if ("descending".equals(order)) {
                for (int i = 0, j = values.length - 1; i < j; i++, j--) {
                    double tmp = values[i];
                    values[i] = values[j];
                    values[j] = tmp;
                }
            } else if ("shuffled".equals(order)) {
                shuffleSeed = 0x9E3779B97F4A7C15L ^ itemCount ^ Double.doubleToLongBits(compression);
                java.util.Random random = new java.util.Random(shuffleSeed);
                for (int i = values.length - 1; i > 0; i--) {
                    int j = random.nextInt(i + 1);
                    double tmp = values[i];
                    values[i] = values[j];
                    values[j] = tmp;
                }
            } else {
                shuffleSeed = 0x9E3779B97F4A7C15L ^ itemCount ^ Double.doubleToLongBits(compression);
            }
        }

        @Setup(Level.Invocation)
        public void setupDigest() {
            digest = new com.tdunning.math.stats.MergingDigest(compression);
            for (int i = 0; i < values.length; i++) {
                digest.add(values[i]);
            }
        }
    }

    @Benchmark
    public void compress(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.digest.compress();
        blackhole.consume(state.digest.centroidCount());
    }
}