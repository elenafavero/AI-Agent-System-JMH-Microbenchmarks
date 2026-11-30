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
public class FlowableFlatmap_WithFunctionBooleanIntInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"true", "false"})
        public boolean delayErrors;

        @Param({"8", "32"})
        public int maxConcurrency;

        @Param({"16", "128"})
        public int bufferSize;

        @Param({"2", "8"})
        public int mapperFanout;

        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>> mapper;
        public java.util.List<java.lang.Integer> values;
        public java.util.List<org.reactivestreams.Publisher<? extends java.lang.Integer>> innerPublishers;

        @Setup(Level.Trial)
        public void setup() {
            values = new java.util.ArrayList<java.lang.Integer>(itemCount);
            innerPublishers = new java.util.ArrayList<org.reactivestreams.Publisher<? extends java.lang.Integer>>(itemCount);

            for (int i = 0; i < itemCount; i++) {
                java.lang.Integer value = java.lang.Integer.valueOf(i + 1);
                values.add(value);

                java.util.List<java.lang.Integer> innerValues = new java.util.ArrayList<java.lang.Integer>(mapperFanout);
                for (int j = 0; j < mapperFanout; j++) {
                    innerValues.add(java.lang.Integer.valueOf(value.intValue() + j));
                }
                innerPublishers.add(io.reactivex.rxjava3.core.Flowable.fromIterable(innerValues));
            }

            source = io.reactivex.rxjava3.core.Flowable.fromIterable(values);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>>() {
                @Override
                public org.reactivestreams.Publisher<? extends java.lang.Integer> apply(java.lang.Integer v) {
                    return innerPublishers.get(v.intValue() - 1);
                }
            };
        }
    }

    @Benchmark
    public void flatMap(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> result =
                state.source.flatMap(state.mapper, state.delayErrors, state.maxConcurrency, state.bufferSize);
        blackhole.consume(result);
        result.blockingSubscribe(blackhole::consume);
    }
}