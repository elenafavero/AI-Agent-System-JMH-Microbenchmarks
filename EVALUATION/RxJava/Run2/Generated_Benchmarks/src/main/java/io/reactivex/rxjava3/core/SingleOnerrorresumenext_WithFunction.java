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
public class SingleOnerrorresumenext_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int value;
        public java.lang.String errorMessage;
        public io.reactivex.rxjava3.functions.Function<? super java.lang.Throwable, ? extends io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer>> fallbackSupplier;
        public io.reactivex.rxjava3.core.Single<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            value = itemCount;
            errorMessage = "benchmark-error-" + itemCount;
            fallbackSupplier = new io.reactivex.rxjava3.functions.Function<java.lang.Throwable, io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer> apply(java.lang.Throwable throwable) {
                    return io.reactivex.rxjava3.core.Single.just(value);
                }
            };
            source = io.reactivex.rxjava3.core.Single.error(new java.lang.IllegalStateException(errorMessage));
        }
    }

    @Benchmark
    public void onErrorResumeNext(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Single<java.lang.Integer> resumed = state.source.onErrorResumeNext(state.fallbackSupplier);
        blackhole.consume(resumed);
        java.lang.Integer result = resumed.blockingGet();
        blackhole.consume(result);
    }
}