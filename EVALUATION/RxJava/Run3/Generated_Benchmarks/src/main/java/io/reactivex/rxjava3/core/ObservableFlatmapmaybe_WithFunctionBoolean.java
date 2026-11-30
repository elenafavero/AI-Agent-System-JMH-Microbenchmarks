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
public class ObservableFlatmapmaybe_WithFunctionBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        @Param({"true", "false"})
        public boolean delayErrors;

        public int baseValue;
        public java.lang.Integer[] values;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, ? extends io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>> mapper;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> result;

        @Setup(Level.Trial)
        public void setup() {
            baseValue = 7;
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = baseValue + i;
            }
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer> apply(java.lang.Integer t) {
                    return io.reactivex.rxjava3.core.Maybe.just(t + baseValue);
                }
            };
            source = io.reactivex.rxjava3.core.Observable.fromArray(values);
            result = source.flatMapMaybe(mapper, delayErrors);
        }
    }

    @Benchmark
    public void flatMapMaybe(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.values);
        blackhole.consume(state.mapper);
        blackhole.consume(state.source);
        blackhole.consume(state.result);
        state.result.blockingSubscribe(blackhole::consume);
    }
}