package io.reactivex.rxjava3.parallel;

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
public class ParallelFlowableFlatmap_WithFunctionBooleanIntInt {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"128", "1024"})
        public int itemCount;

        @Param({"false", "true"})
        public boolean delayError;

        @Param({"2", "8"})
        public int maxConcurrency;

        @Param({"16", "64"})
        public int prefetch;

        public int innerCount;
        public io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>> mapper;

        @Setup(Level.Trial)
        public void setup() {
            innerCount = 4;
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount).parallel();
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>>() {
                @Override
                public org.reactivestreams.Publisher<? extends java.lang.Integer> apply(java.lang.Integer v) {
                    return io.reactivex.rxjava3.core.Flowable.range(v, innerCount);
                }
            };
        }
    }

    @Benchmark
    public void flatMap(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallelFlowable =
                state.source.flatMap(state.mapper, state.delayError, state.maxConcurrency, state.prefetch);
        blackhole.consume(parallelFlowable);
        java.util.List<java.lang.Integer> result = parallelFlowable.sequential().toList().blockingGet();
        blackhole.consume(result);
    }
}