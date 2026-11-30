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
public class FlowableConcatmap_WithFunctionInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"2", "16"})
        public int prefetch;

        public int innerCount;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>> mapper;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            innerCount = 4;
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>>() {
                @Override
                public org.reactivestreams.Publisher<? extends java.lang.Integer> apply(java.lang.Integer v) {
                    return io.reactivex.rxjava3.core.Flowable.range(v, innerCount);
                }
            };
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
        }
    }

    @Benchmark
    public void concatMap(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable =
                state.source.concatMap(state.mapper, state.prefetch);
        blackhole.consume(flowable);
        java.util.List<java.lang.Integer> values = flowable.toList().blockingGet();
        blackhole.consume(values);
        for (java.lang.Integer value : values) {
            blackhole.consume(value);
        }
    }
}