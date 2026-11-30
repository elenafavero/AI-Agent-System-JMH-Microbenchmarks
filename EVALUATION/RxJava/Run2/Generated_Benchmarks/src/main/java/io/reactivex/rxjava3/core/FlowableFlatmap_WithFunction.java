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
public class FlowableFlatmap_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"1", "8"})
        public int innerCount;

        public java.lang.Integer[] boxedValues;
        public Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>> mapper;

        @Setup(Level.Trial)
        public void setup() {
            boxedValues = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                boxedValues[i] = i + 1;
            }
            source = Flowable.fromArray(boxedValues);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>>() {
                @Override
                public org.reactivestreams.Publisher<? extends java.lang.Integer> apply(java.lang.Integer value) {
                    return Flowable.range(value, innerCount);
                }
            };
        }
    }

    @Benchmark
    public void flatMap(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        Flowable<java.lang.Integer> flow = state.source.flatMap(state.mapper);
        blackhole.consume(flow);
        flow.blockingForEach(new io.reactivex.rxjava3.functions.Consumer<java.lang.Integer>() {
            @Override
            public void accept(java.lang.Integer t) {
                blackhole.consume(t);
            }
        });
    }
}