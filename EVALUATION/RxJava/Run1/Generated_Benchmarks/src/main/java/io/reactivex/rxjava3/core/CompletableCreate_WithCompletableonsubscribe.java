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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@org.openjdk.jmh.annotations.Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class CompletableCreate_WithCompletableonsubscribe {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int work;

        public int value;
        public io.reactivex.rxjava3.core.CompletableOnSubscribe source;
        public io.reactivex.rxjava3.functions.Action onComplete;
        public io.reactivex.rxjava3.functions.Consumer<java.lang.Throwable> onError;

        @Setup(Level.Iteration)
        public void setup() {
            value = 1;

            source = new io.reactivex.rxjava3.core.CompletableOnSubscribe() {
                @Override
                public void subscribe(io.reactivex.rxjava3.core.CompletableEmitter emitter) throws Throwable {
                    int acc = value;
                    for (int i = 0; i < work; i++) {
                        acc = (acc * 31) + (i ^ value);
                    }
                    value = acc;
                    emitter.onComplete();
                }
            };

            onComplete = new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    value ^= 0x9E3779B9;
                }
            };

            onError = new io.reactivex.rxjava3.functions.Consumer<java.lang.Throwable>() {
                @Override
                public void accept(java.lang.Throwable throwable) {
                    throw new RuntimeException(throwable);
                }
            };
        }
    }

    @Benchmark
    public void createAndSubscribe(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.create(state.source);
        blackhole.consume(completable);
        io.reactivex.rxjava3.disposables.Disposable disposable = completable.subscribe(state.onComplete, state.onError);
        blackhole.consume(disposable);
        blackhole.consume(state.value);
    }
}