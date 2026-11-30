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
public class FlowableFlatmapmaybe_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;
        public java.util.List<java.lang.Integer> values;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>> mapper;

        @Setup(Level.Trial)
        public void setup() {
            baseValue = 7;
            values = new java.util.ArrayList<java.lang.Integer>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                values.add(baseValue + i);
            }
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer> apply(java.lang.Integer v) {
                    return io.reactivex.rxjava3.core.Maybe.just(v + 1);
                }
            };
        }
    }

    @Benchmark
    public void flatMapMaybe(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source =
                io.reactivex.rxjava3.core.Flowable.fromIterable(state.values);
        blackhole.consume(source);

        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> result = source.flatMapMaybe(state.mapper);
        blackhole.consume(result);

        java.util.List<java.lang.Integer> output = result.toList().blockingGet();
        blackhole.consume(output);
    }
}