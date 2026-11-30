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
public class FlowableFlatmap_WithFunctionBooleanIntInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"true", "false"})
        public boolean delayErrors;

        @Param({"4", "16"})
        public int maxConcurrency;

        @Param({"8", "32"})
        public int bufferSize;

        public int innerCount;
        public io.reactivex.rxjava3.core.Flowable<Integer> source;
        public io.reactivex.rxjava3.functions.Function<Integer, org.reactivestreams.Publisher<? extends Integer>> mapper;

        @Setup(Level.Trial)
        public void setup() {
            innerCount = 4;
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            mapper = new io.reactivex.rxjava3.functions.Function<Integer, org.reactivestreams.Publisher<? extends Integer>>() {
                @Override
                public org.reactivestreams.Publisher<? extends Integer> apply(Integer value) {
                    return io.reactivex.rxjava3.core.Flowable.range(value, innerCount);
                }
            };
        }
    }

    @Benchmark
    public void flatMap(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Flowable<Integer> flow =
                state.source.flatMap(state.mapper, state.delayErrors, state.maxConcurrency, state.bufferSize);
        blackhole.consume(flow);
        java.util.List<Integer> result = flow.toList().blockingGet();
        blackhole.consume(result);
    }
}