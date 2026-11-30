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
public class MaybeSwitchifempty_WithSinglesource {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int value;
        public java.util.List<Integer> values;
        public io.reactivex.rxjava3.core.Maybe<Integer> nonEmptySource;
        public io.reactivex.rxjava3.core.Maybe<Integer> emptySource;
        public io.reactivex.rxjava3.core.Single<Integer> fallbackSingle;

        @Setup(Level.Trial)
        public void setup() {
            value = itemCount;
            values = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                values.add(i + value);
            }
            nonEmptySource = io.reactivex.rxjava3.core.Maybe.just(values.get(itemCount / 2));
            emptySource = io.reactivex.rxjava3.core.Maybe.empty();
            fallbackSingle = io.reactivex.rxjava3.core.Single.fromCallable(() -> values.get(itemCount - 1));
        }
    }

    @Benchmark
    public void switchIfEmptyNonEmpty(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Single<Integer> result =
                state.nonEmptySource.switchIfEmpty(state.fallbackSingle);
        blackhole.consume(result);
        Integer value = result.blockingGet();
        blackhole.consume(value);
    }

    @Benchmark
    public void switchIfEmptyEmpty(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Single<Integer> result =
                state.emptySource.switchIfEmpty(state.fallbackSingle);
        blackhole.consume(result);
        Integer value = result.blockingGet();
        blackhole.consume(value);
    }
}