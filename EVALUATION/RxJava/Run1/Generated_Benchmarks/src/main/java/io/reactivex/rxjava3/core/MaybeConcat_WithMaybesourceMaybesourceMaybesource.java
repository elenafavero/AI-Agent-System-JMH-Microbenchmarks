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
public class MaybeConcat_WithMaybesourceMaybesourceMaybesource {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public int baseValue;
        public io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>[] sources;

        @Setup
        public void setup() {
            baseValue = itemCount;
            sources = new io.reactivex.rxjava3.core.MaybeSource[itemCount];
            for (int i = 0; i < itemCount; i++) {
                sources[i] = io.reactivex.rxjava3.core.Maybe.just(baseValue + i);
            }
        }
    }

    @Benchmark
    public void concat(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer>[] sources = state.sources;
        int limit = sources.length - 2;
        for (int i = 0; i < limit; i++) {
            io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer> source1 = sources[i];
            io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer> source2 = sources[i + 1];
            io.reactivex.rxjava3.core.MaybeSource<? extends java.lang.Integer> source3 = sources[i + 2];
            blackhole.consume(source1);
            blackhole.consume(source2);
            blackhole.consume(source3);
            io.reactivex.rxjava3.core.Maybe.concat(source1, source2, source3)
                    .blockingSubscribe(blackhole::consume);
        }
    }
}