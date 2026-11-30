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
public class CentroidCompareto_WithCentroid {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        public double leftBase;
        public double rightBase;
        public int leftWeight;
        public int rightWeight;
        public int sameMeanIdBase;
        public com.tdunning.math.stats.Centroid[] differentMeanLeft;
        public com.tdunning.math.stats.Centroid[] differentMeanRight;
        public com.tdunning.math.stats.Centroid[] sameMeanLowerId;
        public com.tdunning.math.stats.Centroid[] sameMeanHigherId;

        @Setup(Level.Trial)
        public void setup() {
            leftBase = 100.25d;
            rightBase = 100.75d;
            leftWeight = 3;
            rightWeight = 5;
            sameMeanIdBase = 1000;

            differentMeanLeft = new com.tdunning.math.stats.Centroid[itemCount];
            differentMeanRight = new com.tdunning.math.stats.Centroid[itemCount];
            sameMeanLowerId = new com.tdunning.math.stats.Centroid[itemCount];
            sameMeanHigherId = new com.tdunning.math.stats.Centroid[itemCount];

            for (int i = 0; i < itemCount; i++) {
                double offset = (i % 17) * 0.125d;
                differentMeanLeft[i] = new com.tdunning.math.stats.Centroid(leftBase + offset, leftWeight + (i % 3), sameMeanIdBase + i * 2);
                differentMeanRight[i] = new com.tdunning.math.stats.Centroid(rightBase + offset, rightWeight + (i % 5), sameMeanIdBase + i * 2 + 1);

                double sharedMean = 200.5d + offset;
                sameMeanLowerId[i] = new com.tdunning.math.stats.Centroid(sharedMean, 2 + (i % 4), sameMeanIdBase + i * 2);
                sameMeanHigherId[i] = new com.tdunning.math.stats.Centroid(sharedMean, 6 + (i % 4), sameMeanIdBase + i * 2 + 1);
            }
        }
    }

    @Benchmark
    public void compareToDifferentMean(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.differentMeanLeft[i].compareTo(state.differentMeanRight[i]));
        }
    }

    @Benchmark
    public void compareToSameMeanDifferentId(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.sameMeanLowerId[i].compareTo(state.sameMeanHigherId[i]));
        }
    }
}