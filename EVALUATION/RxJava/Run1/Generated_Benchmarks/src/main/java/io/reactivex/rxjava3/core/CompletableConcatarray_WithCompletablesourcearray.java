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
public class CompletableConcatarray_WithCompletablesourcearray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.core.CompletableSource[] sources;
        public int baseValue;

        @Setup
        public void setup() {
            baseValue = 1;
            sources = new io.reactivex.rxjava3.core.CompletableSource[itemCount];
            for (int i = 0; i < itemCount; i++) {
                final int value = baseValue + i;
                sources[i] = io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                    @Override
                    public void run() throws java.lang.Throwable {
                        java.lang.Integer.valueOf(value).hashCode();
                    }
                });
            }
        }
    }

    @Benchmark
    public void concatArray(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.CompletableSource[] localSources = state.sources;
        blackhole.consume(localSources);
        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.concatArray(localSources);
        blackhole.consume(completable);
        io.reactivex.rxjava3.disposables.Disposable disposable = completable.subscribe(new io.reactivex.rxjava3.functions.Action() {
            @Override
            public void run() throws java.lang.Throwable {
            }
        }, new io.reactivex.rxjava3.functions.Consumer<java.lang.Throwable>() {
            @Override
            public void accept(java.lang.Throwable throwable) throws java.lang.Throwable {
                throw new java.lang.RuntimeException(throwable);
            }
        });
        blackhole.consume(disposable);
        blackhole.consume(disposable.isDisposed());
    }
}