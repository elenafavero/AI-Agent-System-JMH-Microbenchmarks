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
public class MaybeFlatmapsingle_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int baseValue;

        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer>> mapper;
        public int addend;

        @Setup
        public void setup() {
            addend = 7;
            source = io.reactivex.rxjava3.core.Maybe.just(baseValue);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer> apply(java.lang.Integer v) {
                    return io.reactivex.rxjava3.core.Single.just(v + addend);
                }
            };
        }
    }

    @Benchmark
    public void flatMapSingle(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Maybe<java.lang.Integer> source = state.source;
        io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer>> mapper = state.mapper;
        blackhole.consume(source);
        blackhole.consume(mapper);
        io.reactivex.rxjava3.core.Maybe<java.lang.Integer> result = source.flatMapSingle(mapper);
        blackhole.consume(result);
        java.lang.Integer value = result.blockingGet();
        blackhole.consume(value);
    }
}