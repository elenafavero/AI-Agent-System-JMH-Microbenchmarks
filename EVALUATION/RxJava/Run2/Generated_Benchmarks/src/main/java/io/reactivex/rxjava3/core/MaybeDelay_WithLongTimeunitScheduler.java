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
public class MaybeDelay_WithLongTimeunitScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "10"})
        public long time;

        @Param({"1", "100"})
        public int value;

        public java.util.concurrent.TimeUnit unit;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> delayed;

        @Setup
        public void setup() {
            unit = java.util.concurrent.TimeUnit.MILLISECONDS;
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
            delayed = io.reactivex.rxjava3.core.Maybe.just(value).delay(time, unit, scheduler);
        }
    }

    @Benchmark
    public void delay(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer result = state.delayed.blockingGet();
        blackhole.consume(state.delayed);
        blackhole.consume(result);
    }
}