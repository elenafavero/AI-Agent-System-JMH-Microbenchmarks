package io.reactivex.rxjava3.core;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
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
public class FlowableReplay_WithFunctionIntLongTimeunit {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"16", "64"})
        public int bufferSize;

        @Param({"1", "10"})
        public long time;

        public java.util.concurrent.TimeUnit unit;
        public io.reactivex.rxjava3.core.Flowable<Integer> source;
        public io.reactivex.rxjava3.functions.Function<? super io.reactivex.rxjava3.core.Flowable<Integer>, ? extends org.reactivestreams.Publisher<Integer>> selector;

        @Setup
        public void setup() {
            unit = java.util.concurrent.TimeUnit.SECONDS;
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            selector = new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.core.Flowable<Integer>, org.reactivestreams.Publisher<Integer>>() {
                @Override
                public org.reactivestreams.Publisher<Integer> apply(io.reactivex.rxjava3.core.Flowable<Integer> f) {
                    return f.map(new io.reactivex.rxjava3.functions.Function<Integer, Integer>() {
                        @Override
                        public Integer apply(Integer v) {
                            return v + 1;
                        }
                    }).take(itemCount);
                }
            };
        }
    }

    @Benchmark
    public void replay(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Flowable<Integer> flowable =
            state.source.replay(state.selector, state.bufferSize, state.time, state.unit);
        blackhole.consume(flowable);

        java.util.List<Integer> result = flowable.toList().blockingGet();
        blackhole.consume(result);

        for (Integer value : result) {
            blackhole.consume(value);
        }
    }
}