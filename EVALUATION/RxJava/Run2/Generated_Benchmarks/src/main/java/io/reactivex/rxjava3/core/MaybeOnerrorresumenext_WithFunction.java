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
public class MaybeOnerrorresumenext_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int size;

        public int value;
        public int[] data;
        public java.lang.IllegalStateException error;
        public io.reactivex.rxjava3.functions.Function<? super java.lang.Throwable, ? extends io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>> fallbackSupplier;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> errorSource;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> baselineErrorSource;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> resumedPipeline;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> successSource;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> baselineSuccessPipeline;

        @Setup(Level.Trial)
        public void setup() {
            value = 1;
            data = new int[size];
            int seed = size + 31;
            for (int i = 0; i < size; i++) {
                seed = seed * 1664525 + 1013904223;
                data[i] = seed;
            }

            int checksum = 0;
            for (int i = 0; i < size; i++) {
                checksum = checksum * 31 + (data[i] ^ (i + value));
            }

            error = new java.lang.IllegalStateException(java.lang.Integer.toString(checksum));

            fallbackSupplier = new io.reactivex.rxjava3.functions.Function<java.lang.Throwable, io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer> apply(java.lang.Throwable throwable) throws java.lang.Throwable {
                    int sum = value;
                    java.lang.String message = throwable.getMessage();
                    int messageLength = message != null ? message.length() : 0;
                    for (int i = 0; i < data.length; i++) {
                        sum += (data[i] ^ messageLength) + i;
                    }
                    return io.reactivex.rxjava3.core.Maybe.just(sum);
                }
            };

            errorSource = io.reactivex.rxjava3.core.Maybe.error(error);
            baselineErrorSource = io.reactivex.rxjava3.core.Maybe.error(error);
            resumedPipeline = errorSource.onErrorResumeNext(fallbackSupplier);

            int successSum = value;
            for (int i = 0; i < size; i++) {
                successSum += data[i] + i;
            }
            successSource = io.reactivex.rxjava3.core.Maybe.just(successSum);
            baselineSuccessPipeline = successSource;
        }
    }

    @Benchmark
    public void onErrorResumeNext(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        java.lang.Integer result = state.resumedPipeline.blockingGet();
        blackhole.consume(state.resumedPipeline);
        blackhole.consume(result);
    }

    @Benchmark
    public void baselineErrorBlockingGet(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        java.lang.Integer result = state.baselineErrorSource.onErrorReturnItem(state.value).blockingGet();
        blackhole.consume(state.baselineErrorSource);
        blackhole.consume(result);
    }

    @Benchmark
    public void baselineSuccessBlockingGet(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        java.lang.Integer result = state.baselineSuccessPipeline.blockingGet();
        blackhole.consume(state.baselineSuccessPipeline);
        blackhole.consume(result);
    }
}