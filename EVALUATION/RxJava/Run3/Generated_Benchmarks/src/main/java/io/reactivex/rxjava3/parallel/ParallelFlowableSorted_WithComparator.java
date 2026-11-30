package io.reactivex.rxjava3.parallel;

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
public class ParallelFlowableSorted_WithComparator {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"2", "4"})
        public int parallelism;

        public java.lang.Integer[] items;
        public java.util.Comparator<java.lang.Integer> comparator;
        public io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallel;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> sorted;

        @Setup
        public void setup() {
            items = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                items[i] = itemCount - i;
            }
            comparator = java.util.Comparator.naturalOrder();
            parallel = io.reactivex.rxjava3.core.Flowable.fromArray(items).parallel(parallelism);
            sorted = parallel.sorted(comparator);
        }
    }

    @Benchmark
    public void sorted(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.parallel);
        blackhole.consume(state.sorted);

        state.sorted.blockingSubscribe(new io.reactivex.rxjava3.functions.Consumer<java.lang.Integer>() {
            @Override
            public void accept(java.lang.Integer value) {
                blackhole.consume(value);
            }
        });
    }
}