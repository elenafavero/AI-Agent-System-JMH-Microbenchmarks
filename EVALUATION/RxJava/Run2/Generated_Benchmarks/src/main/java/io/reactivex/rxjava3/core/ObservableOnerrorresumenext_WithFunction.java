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
public class ObservableOnerrorresumenext_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int startValue;
        public java.util.List<java.lang.Integer> sourceData;
        public java.util.List<java.lang.Integer> fallbackData;
        public java.lang.RuntimeException error;
        public io.reactivex.rxjava3.functions.Function<java.lang.Throwable, io.reactivex.rxjava3.core.ObservableSource<? extends java.lang.Integer>> fallbackFunction;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> resumed;

        @Setup
        public void setup() {
            startValue = 1;
            sourceData = new java.util.ArrayList<>(itemCount);
            fallbackData = new java.util.ArrayList<>(itemCount);

            for (int i = 0; i < itemCount; i++) {
                sourceData.add(startValue + i);
                fallbackData.add(startValue + itemCount + i);
            }

            error = new java.lang.RuntimeException("benchmark-error-" + itemCount);

            final io.reactivex.rxjava3.core.Observable<java.lang.Integer> fallback =
                    io.reactivex.rxjava3.core.Observable.fromIterable(fallbackData);

            fallbackFunction =
                    new io.reactivex.rxjava3.functions.Function<java.lang.Throwable, io.reactivex.rxjava3.core.ObservableSource<? extends java.lang.Integer>>() {
                        @Override
                        public io.reactivex.rxjava3.core.ObservableSource<? extends java.lang.Integer> apply(java.lang.Throwable throwable) {
                            return fallback;
                        }
                    };

            io.reactivex.rxjava3.core.Observable<java.lang.Integer> source =
                    io.reactivex.rxjava3.core.Observable.fromIterable(sourceData)
                            .concatWith(io.reactivex.rxjava3.core.Observable.<java.lang.Integer>error(error));

            resumed = source.onErrorResumeNext(fallbackFunction);
        }
    }

    @Benchmark
    public void onErrorResumeNext(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        blackhole.consume(state.resumed);
        state.resumed.blockingSubscribe(
                new io.reactivex.rxjava3.functions.Consumer<java.lang.Integer>() {
                    @Override
                    public void accept(java.lang.Integer value) {
                        blackhole.consume(value);
                    }
                },
                new io.reactivex.rxjava3.functions.Consumer<java.lang.Throwable>() {
                    @Override
                    public void accept(java.lang.Throwable throwable) {
                        blackhole.consume(throwable);
                    }
                },
                new io.reactivex.rxjava3.functions.Action() {
                    @Override
                    public void run() {
                        blackhole.consume(state.itemCount);
                    }
                }
        );
    }
}