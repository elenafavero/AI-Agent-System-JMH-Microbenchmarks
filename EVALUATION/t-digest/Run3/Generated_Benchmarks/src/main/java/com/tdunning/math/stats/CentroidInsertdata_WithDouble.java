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

        public double initialValue;
        public double inputValueBase;
        public int initialId;

        @Setup(Level.Iteration)
        public void setUp() {
            initialValue = 42.123d;
            inputValueBase = 17.75d;
            initialId = 1;
        }
    }

    @Benchmark
    public void insertData(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.Centroid centroid =
                new com.tdunning.math.stats.Centroid(state.initialValue, state.initialId, true);
        for (int i = 0; i < state.itemCount; i++) {
            centroid.insertData(state.inputValueBase + i);
        }
        blackhole.consume(centroid.data());
        blackhole.consume(centroid.count());
        blackhole.consume(centroid.mean());
    }
}