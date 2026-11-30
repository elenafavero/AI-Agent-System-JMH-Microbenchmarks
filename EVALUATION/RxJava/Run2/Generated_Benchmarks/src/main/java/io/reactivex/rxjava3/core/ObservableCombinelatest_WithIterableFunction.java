package io.reactivex.rxjava3.core;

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
public class ObservableCombinelatest_WithIterableFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100"})
        public int itemCount;

        @Param({"2", "4"})
        public int sourceCount;

        public java.lang.Iterable<? extends io.reactivex.rxjava3.core.ObservableSource<? extends java.lang.Integer>> sources;
        public io.reactivex.rxjava3.functions.Function<java.lang.Object[], java.lang.Integer> combiner;
        public int baseValue;

        @Setup(Level.Trial)
        public void setup() {
            baseValue = 7;
            java.util.List<io.reactivex.rxjava3.core.ObservableSource<? extends java.lang.Integer>> list =
                    new java.util.ArrayList<io.reactivex.rxjava3.core.ObservableSource<? extends java.lang.Integer>>(sourceCount);
            for (int i = 0; i < sourceCount; i++) {
                java.lang.Integer[] values = new java.lang.Integer[itemCount];
                int offset = baseValue + i;
                for (int j = 0; j < itemCount; j++) {
                    values[j] = offset + j;
                }
                list.add(io.reactivex.rxjava3.core.Observable.fromArray(values));
            }
            sources = list;
            combiner = new io.reactivex.rxjava3.functions.Function<java.lang.Object[], java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Object[] objects) {
                    int sum = 0;
                    for (java.lang.Object object : objects) {
                        sum += ((java.lang.Integer) object).intValue();
                    }
                    return sum;
                }
            };
        }
    }

    @Benchmark
    public void combineLatestIterableFunction(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> observable =
                io.reactivex.rxjava3.core.Observable.combineLatest(state.sources, state.combiner);
        blackhole.consume(observable);

        java.util.List<java.lang.Integer> results = observable.toList().blockingGet();
        blackhole.consume(results);

        for (java.lang.Integer value : results) {
            blackhole.consume(value);
        }
    }
}