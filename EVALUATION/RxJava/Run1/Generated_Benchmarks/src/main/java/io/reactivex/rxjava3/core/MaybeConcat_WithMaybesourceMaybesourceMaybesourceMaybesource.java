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
public class MaybeConcat_WithMaybesourceMaybesourceMaybesourceMaybesource {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int value;

        @Param({"allJust", "mixed"})
        public java.lang.String sourceMode;

        public io.reactivex.rxjava3.core.MaybeSource<java.lang.Integer> source1;
        public io.reactivex.rxjava3.core.MaybeSource<java.lang.Integer> source2;
        public io.reactivex.rxjava3.core.MaybeSource<java.lang.Integer> source3;
        public io.reactivex.rxjava3.core.MaybeSource<java.lang.Integer> source4;

        @Setup(Level.Trial)
        public void setup() {
            if ("mixed".equals(sourceMode)) {
                source1 = io.reactivex.rxjava3.core.Maybe.just(value);
                source2 = io.reactivex.rxjava3.core.Maybe.empty();
                source3 = io.reactivex.rxjava3.core.Maybe.just(value + 2);
                source4 = io.reactivex.rxjava3.core.Maybe.just(value + 3);
            } else {
                source1 = io.reactivex.rxjava3.core.Maybe.just(value);
                source2 = io.reactivex.rxjava3.core.Maybe.just(value + 1);
                source3 = io.reactivex.rxjava3.core.Maybe.just(value + 2);
                source4 = io.reactivex.rxjava3.core.Maybe.just(value + 3);
            }
        }
    }

    @Benchmark
    public void concat(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable =
                io.reactivex.rxjava3.core.Maybe.concat(state.source1, state.source2, state.source3, state.source4);
        blackhole.consume(flowable);

        flowable.blockingForEach(blackhole::consume);
    }
}