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
public class ObservableConcatmapeager_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        @Param({"4", "16"})
        public int innerCount;

        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.ObservableSource<java.lang.Integer>> mapper;

        @Setup(Level.Trial)
        public void setup() {
            source = io.reactivex.rxjava3.core.Observable.range(1, itemCount);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.ObservableSource<java.lang.Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.ObservableSource<java.lang.Integer> apply(java.lang.Integer value) {
                    return io.reactivex.rxjava3.core.Observable.range(value, innerCount);
                }
            };
        }
    }

    @Benchmark
    public void concatMapEager(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> result = state.source.concatMapEager(state.mapper);
        blackhole.consume(result);
        java.util.List<java.lang.Integer> values = result.toList().blockingGet();
        blackhole.consume(values);
        for (java.lang.Integer value : values) {
            blackhole.consume(value);
        }
    }
}