package io.reactivex.rxjava3.core;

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
public class ObservableGroupby_WithFunctionBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"true", "false"})
        public boolean delayError;

        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer> keySelector;

        @Setup
        public void setup() {
            java.lang.Integer[] items = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                items[i] = i;
            }
            source = io.reactivex.rxjava3.core.Observable.fromArray(items);
            keySelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer value) {
                    return value % 16;
                }
            };
        }
    }

    @Benchmark
    public void groupBy(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<io.reactivex.rxjava3.observables.GroupedObservable<java.lang.Integer, java.lang.Integer>> grouped =
                state.source.groupBy(state.keySelector, state.delayError);
        blackhole.consume(grouped);

        java.util.List<io.reactivex.rxjava3.observables.GroupedObservable<java.lang.Integer, java.lang.Integer>> groups =
                grouped.toList().blockingGet();
        blackhole.consume(groups);

        for (io.reactivex.rxjava3.observables.GroupedObservable<java.lang.Integer, java.lang.Integer> group : groups) {
            blackhole.consume(group);
            java.lang.Integer key = group.getKey();
            blackhole.consume(key);

            java.util.List<java.lang.Integer> values = group.toList().blockingGet();
            blackhole.consume(values);

            for (java.lang.Integer value : values) {
                blackhole.consume(value);
            }
        }
    }
}