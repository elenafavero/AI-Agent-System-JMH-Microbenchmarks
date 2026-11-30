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
public class MaybeMerge_WithIterable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int itemCount;

        public int baseValue;
        public java.lang.Iterable<? extends io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>> sources;

        @Setup(Level.Trial)
        public void setup() {
            baseValue = 123;
            java.util.List<io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>> list =
                new java.util.ArrayList<io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                list.add(io.reactivex.rxjava3.core.Maybe.just(baseValue + i));
            }
            sources = list;
        }
    }

    @Benchmark
    public void merge(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Iterable<? extends io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>> localSources = state.sources;
        blackhole.consume(localSources);

        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable = io.reactivex.rxjava3.core.Maybe.merge(localSources);
        blackhole.consume(flowable);

        java.util.List<java.lang.Integer> result = flowable.toList().blockingGet();
        blackhole.consume(result);

        for (java.lang.Integer v : result) {
            blackhole.consume(v);
        }
    }
}