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
public class FlowableGroupby_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"4", "16"})
        public int keySpace;

        public java.lang.Integer[] items;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer> keySelector;
        public int groupPrefetch;

        @Setup(Level.Trial)
        public void setup() {
            items = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                items[i] = i;
            }
            keySelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer v) {
                    return v % keySpace;
                }
            };
            groupPrefetch = itemCount;
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source =
                io.reactivex.rxjava3.core.Flowable.fromArray(state.items);
        blackhole.consume(source);

        io.reactivex.rxjava3.core.Flowable<io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.Integer>> grouped =
                source.groupBy(state.keySelector);
        blackhole.consume(grouped);

        java.util.List<java.util.List<java.lang.Integer>> groups =
                grouped
                .flatMapSingle(
                        new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.Integer>, io.reactivex.rxjava3.core.SingleSource<? extends java.util.List<java.lang.Integer>>>() {
                            @Override
                            public io.reactivex.rxjava3.core.SingleSource<? extends java.util.List<java.lang.Integer>> apply(
                                    io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.Integer> group) {
                                blackhole.consume(group);
                                java.lang.Integer key = group.getKey();
                                blackhole.consume(key);
                                return group.toList();
                            }
                        },
                        false,
                        java.lang.Math.max(1, state.keySpace)
                )
                .toList()
                .blockingGet();
        blackhole.consume(groups);

        for (java.util.List<java.lang.Integer> values : groups) {
            blackhole.consume(values);
            for (java.lang.Integer value : values) {
                blackhole.consume(value);
            }
        }
    }
}