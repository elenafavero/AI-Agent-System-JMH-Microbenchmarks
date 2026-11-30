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
public class ObservableConcatmapeager_WithFunctionIntInt {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100"})
        public int itemCount;

        @Param({"2", "8"})
        public int maxConcurrency;

        @Param({"16", "64"})
        public int bufferSize;

        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.ObservableSource<java.lang.Integer>> mapper;
        public java.util.List<java.lang.Integer> values;
        public int innerSpan;

        @Setup(Level.Trial)
        public void setup() {
            values = new java.util.ArrayList<java.lang.Integer>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                values.add(i + 1);
            }
            innerSpan = java.lang.Math.max(2, bufferSize / 2);
            source = io.reactivex.rxjava3.core.Observable.fromIterable(values);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.ObservableSource<java.lang.Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.ObservableSource<java.lang.Integer> apply(java.lang.Integer v) {
                    return io.reactivex.rxjava3.core.Observable.range(v, innerSpan);
                }
            };
        }
    }

    @Benchmark
    public void concatMapEager(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> result =
                state.source.concatMapEager(state.mapper, state.maxConcurrency, state.bufferSize);
        blackhole.consume(result);

        java.util.List<java.lang.Integer> consumed = result.toList().blockingGet();
        blackhole.consume(consumed);

        for (java.lang.Integer v : consumed) {
            blackhole.consume(v);
        }
    }
}