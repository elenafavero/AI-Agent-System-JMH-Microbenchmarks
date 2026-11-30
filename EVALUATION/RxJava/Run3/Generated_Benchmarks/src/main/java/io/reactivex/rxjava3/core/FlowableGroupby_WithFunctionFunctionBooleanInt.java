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
public class FlowableGroupby_WithFunctionFunctionBooleanInt {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"100", "1000"})
        public int itemCount;

        @Param({"16", "128"})
        public int bufferSize;

        @Param({"true", "false"})
        public boolean delayError;

        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer> keySelector;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.String> valueSelector;

        @Setup(Level.Trial)
        public void setup() {
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            keySelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer v) {
                    return v % 16;
                }
            };
            valueSelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.String>() {
                @Override
                public java.lang.String apply(java.lang.Integer v) {
                    return java.lang.Integer.toString(v);
                }
            };
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.String>> grouped =
                state.source.groupBy(state.keySelector, state.valueSelector, state.delayError, state.bufferSize);
        blackhole.consume(grouped);

        java.util.List<io.reactivex.rxjava3.core.Flowable<java.lang.String>> collectedGroups =
                grouped.map(new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.String>, io.reactivex.rxjava3.core.Flowable<java.lang.String>>() {
                    @Override
                    public io.reactivex.rxjava3.core.Flowable<java.lang.String> apply(io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.String> group) {
                        blackhole.consume(group);
                        java.lang.Integer key = group.getKey();
                        blackhole.consume(key);
                        io.reactivex.rxjava3.core.Flowable<java.lang.String> mappedGroup =
                                group.map(new io.reactivex.rxjava3.functions.Function<java.lang.String, java.lang.String>() {
                                    @Override
                                    public java.lang.String apply(java.lang.String value) {
                                        blackhole.consume(value);
                                        return value;
                                    }
                                });
                        blackhole.consume(mappedGroup);
                        return mappedGroup;
                    }
                }).toList().blockingGet();

        blackhole.consume(collectedGroups);

        for (io.reactivex.rxjava3.core.Flowable<java.lang.String> groupFlowable : collectedGroups) {
            blackhole.consume(groupFlowable);
            java.util.List<java.lang.String> values = groupFlowable.toList().blockingGet();
            blackhole.consume(values);
            for (java.lang.String value : values) {
                blackhole.consume(value);
            }
        }
    }
}