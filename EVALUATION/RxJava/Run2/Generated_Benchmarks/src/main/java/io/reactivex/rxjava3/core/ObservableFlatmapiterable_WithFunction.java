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
public class ObservableFlatmapiterable_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Iterable<? extends java.lang.Integer>> mapper;
        public java.util.List<java.lang.Integer> values;
        public java.util.List<java.lang.Integer> mappedValues;

        @Setup(Level.Trial)
        public void setup() {
            values = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                values.add(i + 1);
            }

            mappedValues = new java.util.ArrayList<>(3);
            mappedValues.add(itemCount);
            mappedValues.add(itemCount + 1);
            mappedValues.add(itemCount + 2);

            source = io.reactivex.rxjava3.core.Observable.fromIterable(values);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Iterable<? extends java.lang.Integer>>() {
                @Override
                public java.lang.Iterable<? extends java.lang.Integer> apply(java.lang.Integer v) {
                    return mappedValues;
                }
            };
        }
    }

    @Benchmark
    public void flatMapIterable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> observable = state.source.flatMapIterable(state.mapper);
        blackhole.consume(observable);
        java.util.List<java.lang.Integer> result = observable.toList().blockingGet();
        blackhole.consume(result);
        for (java.lang.Integer v : result) {
            blackhole.consume(v);
        }
    }
}