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
public class CentroidInsertdata_WithDouble {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        public com.tdunning.math.stats.Centroid centroid;
        public double[] values;
        public int idSeed;
        public int index;

        @Setup(Level.Trial)
        public void setupTrial() {
            values = new double[itemCount];
            double base = 0.123456789d;
            for (int i = 0; i < itemCount; i++) {
                values[i] = base + (i * 0.5d);
            }
            idSeed = 1000;
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            centroid = new com.tdunning.math.stats.Centroid(values[0], idSeed++, true);
            index = 1;
        }
    }

    @Benchmark
    public void insertData(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = state.index; i < state.itemCount; i++) {
            double value = state.values[i];
            blackhole.consume(value);
            state.centroid.insertData(value);
            blackhole.consume(state.centroid);
        }
        blackhole.consume(state.centroid.mean());
        blackhole.consume(state.centroid.count());
        blackhole.consume(state.centroid.id());
        blackhole.consume(state.centroid.toString());
    }
}