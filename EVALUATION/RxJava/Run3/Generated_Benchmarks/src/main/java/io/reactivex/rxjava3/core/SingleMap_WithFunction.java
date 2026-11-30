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
public class SingleMap_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int inputValue;

        @Param({"1", "10"})
        public int mapperWork;

        public io.reactivex.rxjava3.core.Single<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.String> mapper;

        @Setup
        public void setup() {
            source = io.reactivex.rxjava3.core.Single.just(inputValue);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.String>() {
                @Override
                public java.lang.String apply(java.lang.Integer v) {
                    int x = v.intValue();
                    java.lang.String s = java.lang.Integer.toString(x + 1);
                    for (int i = 0; i < mapperWork; i++) {
                        s = s + ':' + java.lang.Integer.toString(x + i);
                    }
                    return s;
                }
            };
        }
    }

    @Benchmark
    public void map(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        java.lang.String result = state.source.map(state.mapper).blockingGet();
        blackhole.consume(result);
    }
}