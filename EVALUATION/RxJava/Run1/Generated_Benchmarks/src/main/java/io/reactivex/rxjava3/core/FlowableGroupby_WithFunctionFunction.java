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
public class FlowableGroupby_WithFunctionFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int keyMod;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer> keySelector;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.String> valueSelector;

        @Setup(Level.Trial)
        public void setup() {
            keyMod = Math.max(2, itemCount / 10);
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            keySelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer v) {
                    return v % keyMod;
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
    public void groupBy(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.String>> grouped =
                state.source.groupBy(state.keySelector, state.valueSelector);
        blackhole.consume(grouped);

        java.util.List<io.reactivex.rxjava3.core.Single<java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>>>> singles =
                grouped
                        .map(new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.String>, io.reactivex.rxjava3.core.Single<java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>>>>() {
                            @Override
                            public io.reactivex.rxjava3.core.Single<java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>>> apply(
                                    io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.String> g) {
                                blackhole.consume(g);
                                io.reactivex.rxjava3.core.Single<java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>>> single =
                                        g.toList().map(new io.reactivex.rxjava3.functions.Function<java.util.List<java.lang.String>, java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>>>() {
                                            @Override
                                            public java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>> apply(java.util.List<java.lang.String> list) {
                                                blackhole.consume(list);
                                                java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>> entry =
                                                        new java.util.AbstractMap.SimpleImmutableEntry<java.lang.Integer, java.util.List<java.lang.String>>(g.getKey(), list);
                                                blackhole.consume(entry);
                                                return entry;
                                            }
                                        });
                                blackhole.consume(single);
                                return single;
                            }
                        })
                        .toList()
                        .blockingGet();
        blackhole.consume(singles);

        java.util.List<java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>>> results = new java.util.ArrayList<java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>>>(singles.size());
        blackhole.consume(results);

        for (io.reactivex.rxjava3.core.Single<java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>>> single : singles) {
            blackhole.consume(single);
            java.util.Map.Entry<java.lang.Integer, java.util.List<java.lang.String>> entry = single.blockingGet();
            blackhole.consume(entry);
            results.add(entry);
        }

        blackhole.consume(results);
    }
}