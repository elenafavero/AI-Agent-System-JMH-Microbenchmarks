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
public class ObservableFlatmapsingle_WithFunctionBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"true", "false"})
        public boolean delayErrors;

        public int startValue;
        public int singleOffset;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer>> mapper;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;

        @Setup
        public void setup() {
            startValue = 7;
            singleOffset = 13;
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer> apply(java.lang.Integer v) {
                    return io.reactivex.rxjava3.core.Single.just(v + singleOffset);
                }
            };
            source = io.reactivex.rxjava3.core.Observable.range(startValue, itemCount);
        }
    }

    @Benchmark
    public void flatMapSingle(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> result =
                state.source.flatMapSingle(state.mapper, state.delayErrors);
        blackhole.consume(result);
        java.util.List<java.lang.Integer> values = result.toList().blockingGet();
        blackhole.consume(values);
    }
}