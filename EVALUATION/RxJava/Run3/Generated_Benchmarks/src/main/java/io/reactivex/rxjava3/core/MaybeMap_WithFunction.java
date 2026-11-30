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
public class MaybeMap_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int inputValue;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.String> mapper;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> source;
        public io.reactivex.rxjava3.core.Maybe<java.lang.String> mapped;

        @Setup
        public void setup() {
            inputValue = itemCount;
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.String>() {
                @Override
                public java.lang.String apply(java.lang.Integer v) {
                    int n = v.intValue();
                    java.lang.String s = java.lang.Integer.toString(n);
                    for (int i = 0; i < itemCount; i++) {
                        s = s + ':' + java.lang.Integer.toString((n + i) & 1023);
                    }
                    return s;
                }
            };
            source = io.reactivex.rxjava3.core.Maybe.just(java.lang.Integer.valueOf(inputValue));
            mapped = source.map(mapper);
        }
    }

    @Benchmark
    public void mapAndBlockingGet(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Maybe<java.lang.String> localMapped = state.source.map(state.mapper);
        blackhole.consume(localMapped);
        java.lang.String result = localMapped.blockingGet();
        blackhole.consume(result);
    }

    @Benchmark
    public void prebuiltMappedBlockingGet(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.mapped);
        java.lang.String result = state.mapped.blockingGet();
        blackhole.consume(result);
    }
}