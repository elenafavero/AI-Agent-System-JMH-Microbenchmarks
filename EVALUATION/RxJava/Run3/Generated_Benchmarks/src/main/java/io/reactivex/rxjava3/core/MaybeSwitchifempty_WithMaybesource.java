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
public class MaybeSwitchifempty_WithMaybesource {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int presentValue;
        public int fallbackValue;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> emptySource;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> nonEmptySource;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> fallback;

        @Setup
        public void setup() {
            presentValue = itemCount;
            fallbackValue = itemCount + 1;

            emptySource = io.reactivex.rxjava3.core.Maybe.fromCallable(new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    int acc = 0;
                    for (int i = 0; i < itemCount; i++) {
                        acc += (i ^ presentValue);
                    }
                    if (acc == java.lang.Integer.MIN_VALUE) {
                        return presentValue;
                    }
                    return null;
                }
            });

            nonEmptySource = io.reactivex.rxjava3.core.Maybe.fromCallable(new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    int acc = 0;
                    for (int i = 0; i < itemCount; i++) {
                        acc += (i ^ presentValue);
                    }
                    return acc + presentValue;
                }
            });

            fallback = io.reactivex.rxjava3.core.Maybe.fromCallable(new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    int acc = 0;
                    for (int i = 0; i < itemCount; i++) {
                        acc += (i ^ fallbackValue);
                    }
                    return acc + fallbackValue;
                }
            });
        }
    }

    @Benchmark
    public void switchIfEmptyWhenEmpty(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Maybe<java.lang.Integer> result = state.emptySource.switchIfEmpty(state.fallback);
        blackhole.consume(result);

        result.subscribe(new io.reactivex.rxjava3.core.MaybeObserver<java.lang.Integer>() {
            @Override
            public void onSubscribe(io.reactivex.rxjava3.disposables.Disposable d) {
                blackhole.consume(d);
            }

            @Override
            public void onSuccess(java.lang.Integer value) {
                blackhole.consume(value);
            }

            @Override
            public void onError(java.lang.Throwable e) {
                blackhole.consume(e);
            }

            @Override
            public void onComplete() {
                blackhole.consume(0);
            }
        });
    }

    @Benchmark
    public void switchIfEmptyWhenNonEmpty(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Maybe<java.lang.Integer> result = state.nonEmptySource.switchIfEmpty(state.fallback);
        blackhole.consume(result);

        result.subscribe(new io.reactivex.rxjava3.core.MaybeObserver<java.lang.Integer>() {
            @Override
            public void onSubscribe(io.reactivex.rxjava3.disposables.Disposable d) {
                blackhole.consume(d);
            }

            @Override
            public void onSuccess(java.lang.Integer value) {
                blackhole.consume(value);
            }

            @Override
            public void onError(java.lang.Throwable e) {
                blackhole.consume(e);
            }

            @Override
            public void onComplete() {
                blackhole.consume(0);
            }
        });
    }

    @Benchmark
    public void baselineEmpty(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Maybe<java.lang.Integer> result = state.emptySource;
        blackhole.consume(result);

        result.subscribe(new io.reactivex.rxjava3.core.MaybeObserver<java.lang.Integer>() {
            @Override
            public void onSubscribe(io.reactivex.rxjava3.disposables.Disposable d) {
                blackhole.consume(d);
            }

            @Override
            public void onSuccess(java.lang.Integer value) {
                blackhole.consume(value);
            }

            @Override
            public void onError(java.lang.Throwable e) {
                blackhole.consume(e);
            }

            @Override
            public void onComplete() {
                blackhole.consume(0);
            }
        });
    }

    @Benchmark
    public void baselineNonEmpty(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Maybe<java.lang.Integer> result = state.nonEmptySource;
        blackhole.consume(result);

        result.subscribe(new io.reactivex.rxjava3.core.MaybeObserver<java.lang.Integer>() {
            @Override
            public void onSubscribe(io.reactivex.rxjava3.disposables.Disposable d) {
                blackhole.consume(d);
            }

            @Override
            public void onSuccess(java.lang.Integer value) {
                blackhole.consume(value);
            }

            @Override
            public void onError(java.lang.Throwable e) {
                blackhole.consume(e);
            }

            @Override
            public void onComplete() {
                blackhole.consume(0);
            }
        });
    }

    @Benchmark
    public void baselineFallback(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Maybe<java.lang.Integer> result = state.fallback;
        blackhole.consume(result);

        result.subscribe(new io.reactivex.rxjava3.core.MaybeObserver<java.lang.Integer>() {
            @Override
            public void onSubscribe(io.reactivex.rxjava3.disposables.Disposable d) {
                blackhole.consume(d);
            }

            @Override
            public void onSuccess(java.lang.Integer value) {
                blackhole.consume(value);
            }

            @Override
            public void onError(java.lang.Throwable e) {
                blackhole.consume(e);
            }

            @Override
            public void onComplete() {
                blackhole.consume(0);
            }
        });
    }
}