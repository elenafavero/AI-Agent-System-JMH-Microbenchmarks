package com.tdunning.math.stats;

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

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class CentroidCompareto_WithCentroid {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        public com.tdunning.math.stats.Centroid left;
        public com.tdunning.math.stats.Centroid rightDifferentMean;
        public com.tdunning.math.stats.Centroid rightSameMeanDifferentId;

        @Setup(Level.Trial)
        public void setup() {
            double baseMean = itemCount * 0.5d + 0.123d;
            int weight = itemCount + 1;
            int leftId = itemCount * 2 + 1;
            int rightId = itemCount * 2 + 2;

            left = new com.tdunning.math.stats.Centroid(baseMean, weight, leftId);
            rightDifferentMean = new com.tdunning.math.stats.Centroid(baseMean + 1.0d, weight + 1, rightId);
            rightSameMeanDifferentId = new com.tdunning.math.stats.Centroid(baseMean, weight + 2, rightId);
        }
    }

    @Benchmark
    public void compareToDifferentMean(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.left.compareTo(state.rightDifferentMean));
        }
    }

    @Benchmark
    public void compareToSameMeanDifferentId(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.left.compareTo(state.rightSameMeanDifferentId));
        }
    }
}