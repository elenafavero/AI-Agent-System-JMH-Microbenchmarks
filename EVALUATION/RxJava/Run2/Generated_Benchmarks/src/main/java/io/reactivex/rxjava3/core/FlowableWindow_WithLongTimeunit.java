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
public class FlowableWindow_WithLongTimeunit {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1000", "10000"})
        public int itemCount;

        @Param({"1", "10"})
        public long timespan;

        public java.util.concurrent.TimeUnit unit;
        public io.reactivex.rxjava3.core.Flowable<Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            unit = java.util.concurrent.TimeUnit.DAYS;
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
        }
    }

    @Benchmark
    public void window(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Flowable<io.reactivex.rxjava3.core.Flowable<Integer>> windowed =
                state.source.window(state.timespan, state.unit);
        blackhole.consume(windowed);

        java.util.List<java.util.List<Integer>> result =
                windowed
                        .concatMapSingle(new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.core.Flowable<Integer>, io.reactivex.rxjava3.core.SingleSource<? extends java.util.List<Integer>>>() {
                            @Override
                            public io.reactivex.rxjava3.core.SingleSource<? extends java.util.List<Integer>> apply(io.reactivex.rxjava3.core.Flowable<Integer> inner) {
                                blackhole.consume(inner);
                                io.reactivex.rxjava3.core.Single<java.util.List<Integer>> collected =
                                        inner.toList();
                                blackhole.consume(collected);
                                return collected;
                            }
                        })
                        .toList()
                        .blockingGet();

        blackhole.consume(result);
    }
}