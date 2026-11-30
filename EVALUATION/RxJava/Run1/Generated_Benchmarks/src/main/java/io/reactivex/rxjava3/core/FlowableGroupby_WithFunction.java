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
        @Param({"10", "1000"})
        public int itemCount;

        public int keyModulo;

        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;

        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer> keySelector;

        @Setup(Level.Trial)
        public void setup() {
            keyModulo = Math.max(2, itemCount / 10);
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount).map(new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer t) {
                    return t;
                }
            });
            keySelector = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer t) {
                    return t % keyModulo;
                }
            };
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.Integer>> grouped =
                state.source.groupBy(state.keySelector);
        blackhole.consume(grouped);

        java.util.List<java.util.List<java.lang.Integer>> result =
                grouped
                        .flatMapSingle(new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.Integer>, io.reactivex.rxjava3.core.SingleSource<? extends java.util.List<java.lang.Integer>>>() {
                            @Override
                            public io.reactivex.rxjava3.core.SingleSource<? extends java.util.List<java.lang.Integer>> apply(io.reactivex.rxjava3.flowables.GroupedFlowable<java.lang.Integer, java.lang.Integer> group) {
                                blackhole.consume(group);
                                java.lang.Integer key = group.getKey();
                                blackhole.consume(key);
                                io.reactivex.rxjava3.core.Single<java.util.List<java.lang.Integer>> listSingle = group.toList();
                                blackhole.consume(listSingle);
                                return listSingle;
                            }
                        })
                        .toList()
                        .blockingGet();

        blackhole.consume(result);
        for (java.util.List<java.lang.Integer> groupValues : result) {
            blackhole.consume(groupValues);
            for (java.lang.Integer value : groupValues) {
                blackhole.consume(value);
            }
        }
    }
}