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
public class ObservableFlatmap_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.core.Observable<Integer> source;
        public io.reactivex.rxjava3.functions.Function<Integer, io.reactivex.rxjava3.core.ObservableSource<Integer>> mapper;
        public int innerOffset;

        @Setup(Level.Trial)
        public void setup() {
            innerOffset = 3;
            source = io.reactivex.rxjava3.core.Observable.range(1, itemCount);
            mapper = new io.reactivex.rxjava3.functions.Function<Integer, io.reactivex.rxjava3.core.ObservableSource<Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.ObservableSource<Integer> apply(Integer value) {
                    return io.reactivex.rxjava3.core.Observable.range(value, innerOffset);
                }
            };
        }
    }

    @Benchmark
    public void flatMap(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Observable<Integer> result = state.source.flatMap(state.mapper);
        blackhole.consume(result);
        java.util.List<Integer> values = result.toList().blockingGet();
        blackhole.consume(values);
        for (Integer value : values) {
            blackhole.consume(value);
        }
    }
}