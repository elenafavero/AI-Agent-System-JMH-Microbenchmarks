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
public class CompletableAndthen_WithObservablesource {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        public int startValue;
        public io.reactivex.rxjava3.core.Completable completable;
        public io.reactivex.rxjava3.core.ObservableSource<Integer> next;

        @Setup
        public void setup() {
            startValue = 1;
            completable = io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                }
            });
            next = io.reactivex.rxjava3.core.Observable.range(startValue, itemCount);
        }
    }

    @Benchmark
    public void andThen(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Observable<Integer> observable = state.completable.andThen(state.next);
        blackhole.consume(state.completable);
        blackhole.consume(state.next);
        blackhole.consume(observable);
        Integer result = observable.reduce(0, new io.reactivex.rxjava3.functions.BiFunction<Integer, Integer, Integer>() {
            @Override
            public Integer apply(Integer a, Integer b) {
                return a + b;
            }
        }).blockingGet();
        blackhole.consume(result);
    }
}