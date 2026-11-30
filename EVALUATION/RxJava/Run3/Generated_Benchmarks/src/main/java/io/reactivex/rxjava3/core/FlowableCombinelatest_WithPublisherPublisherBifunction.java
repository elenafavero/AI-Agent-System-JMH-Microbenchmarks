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
public class FlowableCombinelatest_WithPublisherPublisherBifunction {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        public int startValue1;
        public int startValue2;
        public org.reactivestreams.Publisher<java.lang.Integer> source1;
        public org.reactivestreams.Publisher<java.lang.Integer> source2;
        public io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer> combiner;

        @Setup(Level.Trial)
        public void setup() {
            startValue1 = 1;
            startValue2 = 2;
            source1 = io.reactivex.rxjava3.core.Flowable.range(startValue1, itemCount);
            source2 = io.reactivex.rxjava3.core.Flowable.range(startValue2, itemCount);
            combiner = new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer a, java.lang.Integer b) {
                    return a + b;
                }
            };
        }
    }

    @Benchmark
    public void combineLatest(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.reactivestreams.Publisher<java.lang.Integer> localSource1 = state.source1;
        org.reactivestreams.Publisher<java.lang.Integer> localSource2 = state.source2;
        io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer> localCombiner = state.combiner;
        blackhole.consume(localSource1);
        blackhole.consume(localSource2);
        blackhole.consume(localCombiner);

        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable =
                io.reactivex.rxjava3.core.Flowable.combineLatest(localSource1, localSource2, localCombiner);
        blackhole.consume(flowable);

        java.util.List<java.lang.Integer> result = flowable.toList().blockingGet();
        blackhole.consume(result);

        for (java.lang.Integer value : result) {
            blackhole.consume(value);
        }
    }
}