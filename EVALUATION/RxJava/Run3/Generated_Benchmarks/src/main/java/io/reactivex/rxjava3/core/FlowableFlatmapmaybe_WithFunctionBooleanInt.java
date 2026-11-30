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
public class FlowableFlatmapmaybe_WithFunctionBooleanInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"true", "false"})
        public boolean delayErrors;

        @Param({"1", "8"})
        public int maxConcurrency;

        public int valueOffset;
        public Flowable<Integer> source;
        public io.reactivex.rxjava3.functions.Function<Integer, io.reactivex.rxjava3.core.MaybeSource<Integer>> mapper;

        @Setup(Level.Trial)
        public void setup() {
            valueOffset = 7;
            source = Flowable.range(1, itemCount);
            mapper = new io.reactivex.rxjava3.functions.Function<Integer, io.reactivex.rxjava3.core.MaybeSource<Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.MaybeSource<Integer> apply(Integer v) {
                    int value = v.intValue();
                    if ((value & 1) == 0) {
                        return io.reactivex.rxjava3.core.Maybe.just(value + valueOffset);
                    }
                    return io.reactivex.rxjava3.core.Maybe.empty();
                }
            };
        }
    }

    @Benchmark
    public void flatMapMaybe(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        Flowable<Integer> flowable = state.source.flatMapMaybe(state.mapper, state.delayErrors, state.maxConcurrency);
        blackhole.consume(flowable);
        flowable.blockingSubscribe(blackhole::consume);
    }
}