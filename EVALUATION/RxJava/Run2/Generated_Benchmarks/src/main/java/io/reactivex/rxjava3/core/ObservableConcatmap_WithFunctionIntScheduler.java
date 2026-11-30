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
public class ObservableConcatmap_WithFunctionIntScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"2", "128"})
        public int bufferSize;

        public int innerCount;
        public int baseValue;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.ObservableSource<? extends java.lang.Integer>> mapper;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            innerCount = 4;
            baseValue = 7;
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.ObservableSource<? extends java.lang.Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.ObservableSource<? extends java.lang.Integer> apply(java.lang.Integer v) {
                    return io.reactivex.rxjava3.core.Observable.range(v + baseValue, innerCount);
                }
            };
            source = io.reactivex.rxjava3.core.Observable.range(1, itemCount);
        }
    }

    @Benchmark
    public void concatMap(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> observable =
                state.source.concatMap(state.mapper, state.bufferSize, state.scheduler);
        blackhole.consume(observable);
        java.util.List<java.lang.Integer> result = observable.toList().blockingGet();
        blackhole.consume(result);
        for (java.lang.Integer value : result) {
            blackhole.consume(value);
        }
    }
}