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
public class SingleFlatmapmaybe_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int inputValue;
        public io.reactivex.rxjava3.core.Single<java.lang.Integer> single;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.MaybeSource<java.lang.String>> mapper;

        @Setup(Level.Trial)
        public void setup() {
            inputValue = itemCount;
            single = io.reactivex.rxjava3.core.Single.just(inputValue);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.MaybeSource<java.lang.String>>() {
                @Override
                public io.reactivex.rxjava3.core.MaybeSource<java.lang.String> apply(java.lang.Integer value) {
                    return io.reactivex.rxjava3.core.Maybe.just(java.lang.String.valueOf(value) + ":" + java.lang.String.valueOf(itemCount));
                }
            };
        }
    }

    @Benchmark
    public void flatMapMaybe(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Maybe<java.lang.String> maybe = state.single.flatMapMaybe(state.mapper);
        blackhole.consume(maybe);
        java.lang.String result = maybe.blockingGet();
        blackhole.consume(result);
    }
}