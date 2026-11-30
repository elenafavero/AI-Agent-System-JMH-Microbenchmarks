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
public class SingleMap_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer> mapper;
        public io.reactivex.rxjava3.core.Single<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            baseValue = 12345;
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer v) {
                    return java.lang.Integer.valueOf(v.intValue() + itemCount);
                }
            };
            source = io.reactivex.rxjava3.core.Single.just(java.lang.Integer.valueOf(baseValue));
        }
    }

    @Benchmark
    public void map(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Single<java.lang.Integer> source = state.source;
        blackhole.consume(source);
        io.reactivex.rxjava3.core.Single<java.lang.Integer> mapped = source.map(state.mapper);
        blackhole.consume(mapped);
        java.lang.Integer result = mapped.blockingGet();
        blackhole.consume(result);
    }
}