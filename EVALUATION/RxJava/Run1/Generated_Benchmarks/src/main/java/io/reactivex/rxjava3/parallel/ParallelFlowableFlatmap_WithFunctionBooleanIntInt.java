package io.reactivex.rxjava3.parallel;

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
public class ParallelFlowableFlatmap_WithFunctionBooleanIntInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"true", "false"})
        public boolean delayError;

        @Param({"8", "32"})
        public int maxConcurrency;

        @Param({"16", "128"})
        public int prefetch;

        @Param({"2", "4"})
        public int parallelism;

        public io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>> mapper;
        public java.util.List<java.lang.Integer> values;
        public int mapperFanout;

        @Setup
        public void setup() {
            values = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                values.add(i + 1);
            }
            mapperFanout = 4;
            source = io.reactivex.rxjava3.core.Flowable.fromIterable(values).parallel(parallelism);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>>() {
                @Override
                public org.reactivestreams.Publisher<? extends java.lang.Integer> apply(java.lang.Integer v) {
                    java.util.List<java.lang.Integer> innerValues = new java.util.ArrayList<>(mapperFanout);
                    for (int i = 0; i < mapperFanout; i++) {
                        innerValues.add(v + i);
                    }
                    return io.reactivex.rxjava3.core.Flowable.fromIterable(innerValues);
                }
            };
        }
    }

    @Benchmark
    public void flatMap(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> result =
                state.source.flatMap(state.mapper, state.delayError, state.maxConcurrency, state.prefetch);
        blackhole.consume(result);
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> sequential = result.sequential();
        blackhole.consume(sequential);
        sequential.blockingSubscribe(blackhole::consume);
    }
}