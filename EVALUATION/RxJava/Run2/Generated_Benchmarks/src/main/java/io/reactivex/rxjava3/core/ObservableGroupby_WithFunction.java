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
@State(Scope.Thread)
public class ObservableGroupby_WithFunction {

    @Param({"10", "1000"})
    public int itemCount;

    public int[] values;
    public java.lang.Integer[] boxedValues;
    public io.reactivex.rxjava3.functions.Function<? super java.lang.Integer, ? extends java.lang.Integer> keySelector;
    public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;

    @Setup(Level.Trial)
    public void setup() {
        values = new int[itemCount];
        boxedValues = new java.lang.Integer[itemCount];
        for (int i = 0; i < itemCount; i++) {
            values[i] = i;
            boxedValues[i] = java.lang.Integer.valueOf(i);
        }
        keySelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
            @Override
            public java.lang.Integer apply(java.lang.Integer value) {
                return java.lang.Integer.valueOf(value.intValue() % 10);
            }
        };
        source = io.reactivex.rxjava3.core.Observable.fromArray(boxedValues);
    }

    @Benchmark
    public void groupBy(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(source);
        blackhole.consume(keySelector);

        source
            .groupBy(keySelector)
            .flatMapSingle(new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.observables.GroupedObservable<? extends java.lang.Integer, java.lang.Integer>, io.reactivex.rxjava3.core.SingleSource<? extends java.util.List<java.lang.Integer>>>() {
                @Override
                public io.reactivex.rxjava3.core.SingleSource<? extends java.util.List<java.lang.Integer>> apply(io.reactivex.rxjava3.observables.GroupedObservable<? extends java.lang.Integer, java.lang.Integer> group) {
                    blackhole.consume(group);
                    blackhole.consume(group.getKey());
                    return group
                        .toList()
                        .doOnSuccess(new io.reactivex.rxjava3.functions.Consumer<java.util.List<java.lang.Integer>>() {
                            @Override
                            public void accept(java.util.List<java.lang.Integer> items) {
                                blackhole.consume(items);
                            }
                        });
                }
            })
            .blockingSubscribe(new io.reactivex.rxjava3.functions.Consumer<java.util.List<java.lang.Integer>>() {
                @Override
                public void accept(java.util.List<java.lang.Integer> items) {
                    blackhole.consume(items);
                    for (java.lang.Integer item : items) {
                        blackhole.consume(item);
                    }
                }
            });
    }
}