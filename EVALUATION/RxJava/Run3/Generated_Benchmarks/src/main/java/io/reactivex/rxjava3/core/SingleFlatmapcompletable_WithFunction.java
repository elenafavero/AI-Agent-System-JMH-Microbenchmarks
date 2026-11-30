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
public class SingleFlatmapcompletable_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;
        public java.lang.Integer[] values;
        public io.reactivex.rxjava3.core.Single<java.lang.Integer> single;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper;

        @Setup
        public void setup() {
            baseValue = itemCount;
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = java.lang.Integer.valueOf(baseValue + i);
            }
            single = io.reactivex.rxjava3.core.Single.just(java.lang.Integer.valueOf(baseValue));
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource>() {
                @Override
                public io.reactivex.rxjava3.core.CompletableSource apply(final java.lang.Integer value) {
                    return io.reactivex.rxjava3.core.Completable.defer(new io.reactivex.rxjava3.functions.Supplier<io.reactivex.rxjava3.core.CompletableSource>() {
                        @Override
                        public io.reactivex.rxjava3.core.CompletableSource get() {
                            return io.reactivex.rxjava3.core.Observable.fromArray(values)
                                .map(new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                                    @Override
                                    public java.lang.Integer apply(java.lang.Integer v) {
                                        return java.lang.Integer.valueOf(v.intValue() ^ value.intValue());
                                    }
                                })
                                .ignoreElements();
                        }
                    });
                }
            };
        }
    }

    @Benchmark
    public void flatMapCompletable(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Single<java.lang.Integer> source = state.single;
        io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper = state.mapper;
        blackhole.consume(source);
        blackhole.consume(mapper);
        io.reactivex.rxjava3.core.Completable completable = source.flatMapCompletable(mapper);
        blackhole.consume(completable);
        completable.blockingAwait();
        blackhole.consume(state.baseValue);
        blackhole.consume(state.itemCount);
        blackhole.consume(state.values);
    }
}