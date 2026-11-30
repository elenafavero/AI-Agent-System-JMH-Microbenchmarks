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
public class MaybeFlatmapcompletable_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"1", "1024"})
        public int value;

        @Param({"complete", "fromRunnable"})
        public java.lang.String mapperKind;

        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> maybe;
        public io.reactivex.rxjava3.core.Completable completableSource;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper;

        @Setup
        public void setup() {
            maybe = io.reactivex.rxjava3.core.Maybe.just(value);

            if ("fromRunnable".equals(mapperKind)) {
                completableSource = io.reactivex.rxjava3.core.Completable.fromRunnable(new java.lang.Runnable() {
                    @Override
                    public void run() {
                    }
                });
            } else {
                completableSource = io.reactivex.rxjava3.core.Completable.complete();
            }

            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource>() {
                @Override
                public io.reactivex.rxjava3.core.CompletableSource apply(java.lang.Integer v) {
                    return completableSource;
                }
            };
        }
    }

    @Benchmark
    public void flatMapCompletable(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Maybe<java.lang.Integer> maybe = state.maybe;
        io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper = state.mapper;
        io.reactivex.rxjava3.core.CompletableSource completableSource = state.completableSource;

        blackhole.consume(state.value);
        blackhole.consume(state.mapperKind);
        blackhole.consume(maybe);
        blackhole.consume(mapper);
        blackhole.consume(completableSource);

        io.reactivex.rxjava3.core.Completable completable = maybe.flatMapCompletable(mapper);
        blackhole.consume(completable);

        completable.blockingAwait();
    }
}