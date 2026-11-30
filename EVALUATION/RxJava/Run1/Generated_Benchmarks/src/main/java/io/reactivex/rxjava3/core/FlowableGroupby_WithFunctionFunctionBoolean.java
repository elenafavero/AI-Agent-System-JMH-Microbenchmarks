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
public class FlowableGroupby_WithFunctionFunctionBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"true", "false"})
        public boolean delayError;

        public int keyMod;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer> keySelector;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.String> valueSelector;

        @Setup(Level.Trial)
        public void setup() {
            keyMod = java.lang.Math.max(1, itemCount / 10);
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            keySelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer value) {
                    return value % keyMod;
                }
            };
            valueSelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.String>() {
                @Override
                public java.lang.String apply(java.lang.Integer value) {
                    return java.lang.Integer.toString(value);
                }
            };
        }
    }

    @Benchmark
    public void groupBy(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.String>> grouped =
                state.source.groupBy(state.keySelector, state.valueSelector, state.delayError);
        blackhole.consume(grouped);

        java.util.List<java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>>> result =
                grouped
                        .flatMapSingle(new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.String>, io.reactivex.rxjava3.core.SingleSource<? extends java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>>>>() {
                            @Override
                            public io.reactivex.rxjava3.core.SingleSource<? extends java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>>> apply(final io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.String> group) {
                                blackhole.consume(group);
                                return group
                                        .toList()
                                        .map(new io.reactivex.rxjava3.functions.Function<java.util.List<java.lang.String>, java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>>>() {
                                            @Override
                                            public java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>> apply(java.util.List<java.lang.String> values) {
                                                blackhole.consume(values);
                                                java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>> entry =
                                                        new java.util.AbstractMap.SimpleImmutableEntry<java.lang.Integer, java.util.List<java.lang.String>>(group.getKey(), values);
                                                blackhole.consume(entry);
                                                return entry;
                                            }
                                        });
                            }
                        }, false, java.lang.Math.max(1, state.itemCount))
                        .toList()
                        .blockingGet();

        blackhole.consume(result);
    }
}