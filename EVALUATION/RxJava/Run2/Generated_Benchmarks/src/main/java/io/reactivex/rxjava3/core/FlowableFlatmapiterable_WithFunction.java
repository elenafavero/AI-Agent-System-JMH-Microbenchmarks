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
public class FlowableFlatmapiterable_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"4", "16"})
        public int itemsPerIterable;

        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Iterable<java.lang.Integer>> mapper;
        public java.util.List<java.lang.Integer> baseIterable;

        @Setup(Level.Trial)
        public void setup() {
            java.util.ArrayList<java.lang.Integer> list = new java.util.ArrayList<>(itemsPerIterable);
            for (int i = 0; i < itemsPerIterable; i++) {
                list.add(i + 1);
            }
            baseIterable = list;
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Iterable<java.lang.Integer>>() {
                @Override
                public java.lang.Iterable<java.lang.Integer> apply(java.lang.Integer t) {
                    return baseIterable;
                }
            };
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
        }
    }

    @Benchmark
    public void flatMapIterable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable = state.source.flatMapIterable(state.mapper);
        blackhole.consume(flowable);
        java.util.List<java.lang.Integer> result = flowable.toList().blockingGet();
        blackhole.consume(result);
        for (java.lang.Integer value : result) {
            blackhole.consume(value);
        }
    }
}