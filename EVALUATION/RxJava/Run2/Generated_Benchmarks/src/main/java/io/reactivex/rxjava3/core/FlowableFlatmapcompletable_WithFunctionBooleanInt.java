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
public class FlowableFlatmapcompletable_WithFunctionBooleanInt {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        @Param({"true", "false"})
        public boolean delayErrors;

        @Param({"1", "8"})
        public int maxConcurrency;

        public java.lang.Integer[] items;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable;
        public int value;

        @Setup(Level.Trial)
        public void setup() {
            value = 777;
            items = new java.lang.Integer[itemCount];
            java.util.Arrays.fill(items, java.lang.Integer.valueOf(value));
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource>() {
                @Override
                public io.reactivex.rxjava3.core.CompletableSource apply(java.lang.Integer t) {
                    return io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                        @Override
                        public void run() {
                            int consumed = t.intValue() + value;
                            if (consumed == java.lang.Integer.MIN_VALUE) {
                                throw new java.lang.IllegalStateException();
                            }
                        }
                    });
                }
            };
            flowable = io.reactivex.rxjava3.core.Flowable.fromArray(items);
        }
    }

    @Benchmark
    public void flatMapCompletable(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable = state.flowable;
        io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper = state.mapper;
        boolean delayErrors = state.delayErrors;
        int maxConcurrency = state.maxConcurrency;

        blackhole.consume(flowable);
        blackhole.consume(mapper);
        blackhole.consume(delayErrors);
        blackhole.consume(maxConcurrency);

        io.reactivex.rxjava3.core.Completable completable = flowable.flatMapCompletable(mapper, delayErrors, maxConcurrency);
        blackhole.consume(completable);

        io.reactivex.rxjava3.disposables.Disposable disposable = completable.subscribe();
        blackhole.consume(disposable);

        completable.blockingAwait();
    }
}