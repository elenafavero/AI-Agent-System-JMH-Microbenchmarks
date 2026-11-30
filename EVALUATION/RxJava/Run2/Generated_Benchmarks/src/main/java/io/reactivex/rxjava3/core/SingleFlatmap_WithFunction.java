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
public class SingleFlatmap_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int value;

        public io.reactivex.rxjava3.core.Single<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.SingleSource<? extends java.lang.String>> mapper;

        @Setup
        public void setup() {
            source = io.reactivex.rxjava3.core.Single.just(value);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.SingleSource<? extends java.lang.String>>() {
                @Override
                public io.reactivex.rxjava3.core.SingleSource<? extends java.lang.String> apply(java.lang.Integer v) {
                    return io.reactivex.rxjava3.core.Single.just(java.lang.String.valueOf(v + value));
                }
            };
        }
    }

    @Benchmark
    public void flatMap(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Single<java.lang.String> single = state.source.flatMap(state.mapper);
        blackhole.consume(single);
        java.lang.String result = single.blockingGet();
        blackhole.consume(result);
    }
}