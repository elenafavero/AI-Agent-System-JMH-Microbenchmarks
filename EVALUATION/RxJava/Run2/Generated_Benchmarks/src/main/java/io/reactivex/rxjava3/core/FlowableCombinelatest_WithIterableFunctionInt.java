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
public class FlowableCombinelatest_WithIterableFunctionInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        @Param({"2", "4"})
        public int sourceCount;

        @Param({"16", "128"})
        public int bufferSize;

        public java.lang.Iterable<? extends org.reactivestreams.Publisher<? extends java.lang.Integer>> sources;
        public io.reactivex.rxjava3.functions.Function<? super java.lang.Object[], ? extends java.lang.Integer> combiner;

        @Setup(Level.Trial)
        public void setup() {
            java.util.List<org.reactivestreams.Publisher<? extends java.lang.Integer>> sourceList =
                    new java.util.ArrayList<org.reactivestreams.Publisher<? extends java.lang.Integer>>(sourceCount);

            for (int i = 0; i < sourceCount; i++) {
                java.lang.Integer[] values = new java.lang.Integer[itemCount];
                int base = (i + 1) * 1000;
                for (int j = 0; j < itemCount; j++) {
                    values[j] = base + j;
                }
                sourceList.add(io.reactivex.rxjava3.core.Flowable.fromArray(values));
            }

            this.sources = sourceList;
            this.combiner = new io.reactivex.rxjava3.functions.Function<java.lang.Object[], java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Object[] objects) {
                    int sum = 0;
                    for (java.lang.Object object : objects) {
                        sum += ((java.lang.Integer) object).intValue();
                    }
                    return sum;
                }
            };
        }
    }

    @Benchmark
    public void combineLatest(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable =
                io.reactivex.rxjava3.core.Flowable.combineLatest(state.sources, state.combiner, state.bufferSize);
        blackhole.consume(flowable);

        java.util.List<java.lang.Integer> results = flowable.toList().blockingGet();
        blackhole.consume(results);

        for (java.lang.Integer value : results) {
            blackhole.consume(value);
        }
    }
}