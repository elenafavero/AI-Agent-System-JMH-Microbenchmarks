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
public class ObservableFlatmap_WithFunctionBooleanInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"true", "false"})
        public boolean delayErrors;

        @Param({"1", "8"})
        public int maxConcurrency;

        public io.reactivex.rxjava3.core.Observable<Integer> source;
        public io.reactivex.rxjava3.functions.Function<Integer, io.reactivex.rxjava3.core.ObservableSource<? extends Integer>> mapper;
        public int innerCount;

        @Setup(Level.Trial)
        public void setup() {
            innerCount = 4;
            source = io.reactivex.rxjava3.core.Observable.range(1, itemCount);
            mapper = new io.reactivex.rxjava3.functions.Function<Integer, io.reactivex.rxjava3.core.ObservableSource<? extends Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.ObservableSource<? extends Integer> apply(Integer value) {
                    return io.reactivex.rxjava3.core.Observable.range(value, innerCount);
                }
            };
        }
    }

    @Benchmark
    public void flatMap(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<Integer> observable =
                state.source.flatMap(state.mapper, state.delayErrors, state.maxConcurrency);
        blackhole.consume(observable);
        Integer result = observable.reduce(0, new io.reactivex.rxjava3.functions.BiFunction<Integer, Integer, Integer>() {
            @Override
            public Integer apply(Integer sum, Integer value) {
                return sum + value;
            }
        }).blockingGet();
        blackhole.consume(result);
    }
}