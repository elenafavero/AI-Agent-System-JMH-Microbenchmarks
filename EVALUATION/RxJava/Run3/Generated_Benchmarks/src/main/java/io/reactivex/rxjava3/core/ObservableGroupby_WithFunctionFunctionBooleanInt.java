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
public class ObservableGroupby_WithFunctionFunctionBooleanInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"16", "128"})
        public int bufferSize;

        @Param({"true", "false"})
        public boolean delayError;

        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer> keySelector;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.String> valueSelector;

        @Setup(Level.Trial)
        public void setup() {
            java.lang.Integer[] items = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                items[i] = i;
            }
            source = io.reactivex.rxjava3.core.Observable.fromArray(items);
            keySelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer v) {
                    return v % 8;
                }
            };
            valueSelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.String>() {
                @Override
                public java.lang.String apply(java.lang.Integer v) {
                    return java.lang.String.valueOf(v);
                }
            };
        }
    }

    @Benchmark
    public void groupBy(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Observable<io.reactivex.rxjava3.observables.GroupedObservable<java.lang.Integer, java.lang.String>> grouped =
                state.source.groupBy(state.keySelector, state.valueSelector, state.delayError, state.bufferSize);
        blackhole.consume(grouped);

        java.util.List<io.reactivex.rxjava3.observables.GroupedObservable<java.lang.Integer, java.lang.String>> groups =
                grouped.toList().blockingGet();
        blackhole.consume(groups);

        for (io.reactivex.rxjava3.observables.GroupedObservable<java.lang.Integer, java.lang.String> group : groups) {
            blackhole.consume(group);
            java.lang.Integer key = group.getKey();
            blackhole.consume(key);
            java.util.List<java.lang.String> values = group.toList().blockingGet();
            blackhole.consume(values);
            for (java.lang.String value : values) {
                blackhole.consume(value);
            }
        }
    }
}