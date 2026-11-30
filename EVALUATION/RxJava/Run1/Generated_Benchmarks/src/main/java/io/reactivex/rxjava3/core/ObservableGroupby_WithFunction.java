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
public class ObservableGroupby_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"4", "16"})
        public int groupMod;

        public java.lang.Integer[] items;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer> keySelector;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            items = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                items[i] = java.lang.Integer.valueOf(i);
            }
            keySelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer v) {
                    return java.lang.Integer.valueOf(v.intValue() % groupMod);
                }
            };
            source = io.reactivex.rxjava3.core.Observable.fromArray(items);
        }
    }

    @Benchmark
    public void groupBy(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.source
            .groupBy(state.keySelector)
            .flatMapSingle(
                new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.observables.GroupedObservable<java.lang.Integer, java.lang.Integer>, io.reactivex.rxjava3.core.SingleSource<java.util.ArrayList<java.lang.Integer>>>() {
                    @Override
                    public io.reactivex.rxjava3.core.SingleSource<java.util.ArrayList<java.lang.Integer>> apply(
                            final io.reactivex.rxjava3.observables.GroupedObservable<java.lang.Integer, java.lang.Integer> group) {
                        blackhole.consume(group);
                        final java.lang.Integer key = group.getKey();
                        blackhole.consume(key);
                        return group.collect(
                            new io.reactivex.rxjava3.functions.Supplier<java.util.ArrayList<java.lang.Integer>>() {
                                @Override
                                public java.util.ArrayList<java.lang.Integer> get() {
                                    java.util.ArrayList<java.lang.Integer> values = new java.util.ArrayList<java.lang.Integer>();
                                    blackhole.consume(values);
                                    return values;
                                }
                            },
                            new io.reactivex.rxjava3.functions.BiConsumer<java.util.ArrayList<java.lang.Integer>, java.lang.Integer>() {
                                @Override
                                public void accept(java.util.ArrayList<java.lang.Integer> container, java.lang.Integer value) {
                                    blackhole.consume(container);
                                    blackhole.consume(value);
                                    container.add(value);
                                }
                            }
                        ).map(
                            new io.reactivex.rxjava3.functions.Function<java.util.ArrayList<java.lang.Integer>, java.util.ArrayList<java.lang.Integer>>() {
                                @Override
                                public java.util.ArrayList<java.lang.Integer> apply(java.util.ArrayList<java.lang.Integer> values) {
                                    blackhole.consume(values);
                                    blackhole.consume(key);
                                    blackhole.consume(java.lang.Integer.valueOf(values.size()));
                                    return values;
                                }
                            }
                        );
                    }
                }
            )
            .blockingSubscribe(
                new io.reactivex.rxjava3.functions.Consumer<java.util.ArrayList<java.lang.Integer>>() {
                    @Override
                    public void accept(java.util.ArrayList<java.lang.Integer> result) {
                        blackhole.consume(result);
                    }
                }
            );
    }
}