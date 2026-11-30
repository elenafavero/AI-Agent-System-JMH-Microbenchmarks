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
public class SingleDelay_WithLongTimeunitScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1000", "100000"})
        public long time;

        @Param({"1", "100"})
        public int value;

        @Param({"16", "256"})
        public int chainLength;

        public java.util.concurrent.TimeUnit unit;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Single<java.lang.Integer> source;
        public io.reactivex.rxjava3.core.Single<java.lang.Integer> delayedSource;
        public io.reactivex.rxjava3.core.Single<java.lang.Integer> scheduledBaseline;
        public java.lang.Integer expected;

        @Setup
        public void setup() {
            unit = java.util.concurrent.TimeUnit.MICROSECONDS;
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();

            io.reactivex.rxjava3.core.Single<java.lang.Integer> s =
                    io.reactivex.rxjava3.core.Single.just(java.lang.Integer.valueOf(value));

            for (int i = 0; i < chainLength; i++) {
                s = s.map(new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                    @Override
                    public java.lang.Integer apply(java.lang.Integer v) {
                        return java.lang.Integer.valueOf(v.intValue() + 1);
                    }
                });
            }

            source = s;
            delayedSource = source.delay(time, unit, scheduler);
            scheduledBaseline = source.observeOn(scheduler);
            expected = java.lang.Integer.valueOf(value + chainLength);
        }
    }

    @Benchmark
    public void baseline(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Single<java.lang.Integer> s = state.source;
        blackhole.consume(s);

        java.lang.Integer v = s.blockingGet();
        blackhole.consume(v);

        if (!state.expected.equals(v)) {
            throw new java.lang.IllegalStateException("Unexpected value: " + v + " expected: " + state.expected);
        }
    }

    @Benchmark
    public void scheduledBaseline(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Single<java.lang.Integer> s = state.scheduledBaseline;
        blackhole.consume(s);

        java.lang.Integer v = s.blockingGet();
        blackhole.consume(v);

        if (!state.expected.equals(v)) {
            throw new java.lang.IllegalStateException("Unexpected value: " + v + " expected: " + state.expected);
        }
    }

    @Benchmark
    public void delay(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Single<java.lang.Integer> s = state.delayedSource;
        blackhole.consume(s);

        java.lang.Integer v = s.blockingGet();
        blackhole.consume(v);

        if (!state.expected.equals(v)) {
            throw new java.lang.IllegalStateException("Unexpected value: " + v + " expected: " + state.expected);
        }
    }
}