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
public class CentroidCompareto_WithCentroid {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        public com.tdunning.math.stats.Centroid[] left;
        public com.tdunning.math.stats.Centroid[] right;

        @Setup
        public void setup() {
            left = new com.tdunning.math.stats.Centroid[itemCount];
            right = new com.tdunning.math.stats.Centroid[itemCount];
            for (int i = 0; i < itemCount; i++) {
                double mean = (i % 17) * 0.5d + (i / 17) * 0.01d;
                int weight = (i % 7) + 1;
                left[i] = new com.tdunning.math.stats.Centroid(mean, weight, i * 2 + 1);
                if ((i & 1) == 0) {
                    right[i] = new com.tdunning.math.stats.Centroid(mean, weight + 1, i * 2 + 2);
                } else {
                    right[i] = new com.tdunning.math.stats.Centroid(mean + 0.25d, weight + 1, i * 2 + 2);
                }
            }
        }
    }

    @Benchmark
    public void compareTo(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            com.tdunning.math.stats.Centroid leftCentroid = state.left[i];
            com.tdunning.math.stats.Centroid rightCentroid = state.right[i];
            blackhole.consume(leftCentroid);
            blackhole.consume(rightCentroid);
            int result = leftCentroid.compareTo(rightCentroid);
            blackhole.consume(result);
        }
    }
}