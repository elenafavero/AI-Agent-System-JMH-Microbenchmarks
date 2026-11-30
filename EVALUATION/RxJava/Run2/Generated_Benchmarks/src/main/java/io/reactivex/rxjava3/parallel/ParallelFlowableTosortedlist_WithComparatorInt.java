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
public class ParallelFlowableTosortedlist_WithComparatorInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"2", "4"})
        public int parallelism;

        public int capacityHint;
        public java.util.Comparator<java.lang.Integer> comparator;
        public java.util.List<java.lang.Integer> values;
        public io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallelFlowable;

        @Setup(Level.Trial)
        public void setup() {
            capacityHint = itemCount;
            comparator = new java.util.Comparator<java.lang.Integer>() {
                @Override
                public int compare(java.lang.Integer a, java.lang.Integer b) {
                    return java.lang.Integer.compare(a, b);
                }
            };
            values = new java.util.ArrayList<java.lang.Integer>(itemCount);
            for (int i = itemCount; i > 0; i--) {
                values.add(i);
            }
            parallelFlowable = io.reactivex.rxjava3.core.Flowable.fromIterable(values).parallel(parallelism);
        }
    }

    @Benchmark
    public void toSortedList(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Flowable<java.util.List<java.lang.Integer>> flowable =
                state.parallelFlowable.toSortedList(state.comparator, state.capacityHint);
        blackhole.consume(flowable);
        java.util.List<java.util.List<java.lang.Integer>> result = flowable.toList().blockingGet();
        blackhole.consume(result);
    }
}