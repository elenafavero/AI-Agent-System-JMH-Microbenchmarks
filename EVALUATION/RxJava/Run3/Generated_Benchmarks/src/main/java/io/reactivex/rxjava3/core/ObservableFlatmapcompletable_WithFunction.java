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
public class ObservableFlatmapcompletable_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        public java.lang.Integer[] values;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public io.reactivex.rxjava3.core.Completable innerCompletable;

        @Setup
        public void setup() {
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = java.lang.Integer.valueOf(i + 1);
            }
            innerCompletable = io.reactivex.rxjava3.core.Completable.complete();
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource>() {
                @Override
                public io.reactivex.rxjava3.core.CompletableSource apply(java.lang.Integer value) {
                    return innerCompletable;
                }
            };
            source = io.reactivex.rxjava3.core.Observable.fromArray(values);
        }
    }

    @Benchmark
    public void flatMapCompletable(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> source = state.source;
        io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper = state.mapper;
        io.reactivex.rxjava3.core.Completable completable = source.flatMapCompletable(mapper);
        blackhole.consume(source);
        blackhole.consume(mapper);
        blackhole.consume(completable);
        completable.blockingAwait();
        blackhole.consume(state.values);
        blackhole.consume(state.innerCompletable);
    }
}