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
public class ObservableGroupby_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        //@Param({"10", "1000"})
        @Param({"10"})
        public int itemCount;

        //@Param({"2", "16"})
        @Param({"2"})
        public int groupCount;

        public java.lang.Integer[] items;

        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer> keySelector;

        @Setup
        public void setup() {
            items = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                items[i] = i;
            }
            keySelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer value) {
                    return value % groupCount;
                }
            };
        }
    }

    @Benchmark
    public void groupBy(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> source =
                io.reactivex.rxjava3.core.Observable.fromArray(state.items);
        blackhole.consume(source);

        io.reactivex.rxjava3.core.Observable<io.reactivex.rxjava3.observables.GroupedObservable<java.lang.Integer, java.lang.Integer>> grouped =
                source.groupBy(state.keySelector);
        blackhole.consume(grouped);

        java.util.List<java.util.List<java.lang.Integer>> result = grouped
                .flatMapSingle(new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.observables.GroupedObservable<java.lang.Integer, java.lang.Integer>, io.reactivex.rxjava3.core.SingleSource<? extends java.util.List<java.lang.Integer>>>() {
                    @Override
                    public io.reactivex.rxjava3.core.SingleSource<? extends java.util.List<java.lang.Integer>> apply(io.reactivex.rxjava3.observables.GroupedObservable<java.lang.Integer, java.lang.Integer> group) {
                        blackhole.consume(group);
                        java.lang.Integer key = group.getKey();
                        blackhole.consume(key);
                        io.reactivex.rxjava3.core.Single<java.util.List<java.lang.Integer>> collected = group.toList();
                        blackhole.consume(collected);
                        return collected;
                    }
                })
                .toList()
                .blockingGet();

        blackhole.consume(result);
        for (java.util.List<java.lang.Integer> groupValues : result) {
            blackhole.consume(groupValues);
            for (java.lang.Integer value : groupValues) {
                blackhole.consume(value);
            }
        }
    }
}