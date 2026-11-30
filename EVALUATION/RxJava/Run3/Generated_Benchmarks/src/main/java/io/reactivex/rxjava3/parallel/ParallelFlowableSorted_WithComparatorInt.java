package io.reactivex.rxjava3.parallel;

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
public class ParallelFlowableSorted_WithComparatorInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"4", "16"})
        public int capacityHint;

        public java.lang.Integer[] boxedValues;
        public java.util.Comparator<java.lang.Integer> comparator;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            boxedValues = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                boxedValues[i] = itemCount - i;
            }
            comparator = new java.util.Comparator<java.lang.Integer>() {
                @Override
                public int compare(java.lang.Integer a, java.lang.Integer b) {
                    return java.lang.Integer.compare(a, b);
                }
            };
            source = io.reactivex.rxjava3.core.Flowable.fromArray(boxedValues);
        }
    }

    @Benchmark
    public void sorted(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallel = state.source.parallel();
        blackhole.consume(parallel);

        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> sorted =
            parallel.sorted(state.comparator, state.capacityHint);
        blackhole.consume(sorted);

        java.util.List<java.lang.Integer> result = sorted.toList().blockingGet();
        blackhole.consume(result);
    }
}