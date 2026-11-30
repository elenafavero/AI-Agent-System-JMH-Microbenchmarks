package io.reactivex.rxjava3.core;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.*;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MaybeConcatmap_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        public java.lang.Integer[] values;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>> mapper;

        @Setup
        public void setup() {
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }
            source = io.reactivex.rxjava3.core.Observable.fromArray(values);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer> apply(java.lang.Integer v) {
                    return io.reactivex.rxjava3.core.Maybe.just(v);
                }
            };
        }
    }

    @Benchmark
    public void concatMap(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> pipeline = state.source.concatMapMaybe(state.mapper);
        blackhole.consume(pipeline);
        java.util.List<java.lang.Integer> result = pipeline.toList().blockingGet();
        blackhole.consume(result);
    }
}