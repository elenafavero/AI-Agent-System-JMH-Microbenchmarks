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
public class MaybeSubscribeon_WithScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int value;

        @Param({"single", "computation"})
        public String schedulerType;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> source;

        @Setup(Level.Iteration)
        public void setup() {
            if ("single".equals(schedulerType)) {
                scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
            } else {
                scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
            }

            source = io.reactivex.rxjava3.core.Maybe.fromCallable(new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    int v = value;
                    int mixed = v;
                    for (int i = 0; i < 64; i++) {
                        mixed = ((mixed * 31) ^ (mixed >>> 1)) + 17 + i;
                    }
                    return java.lang.Integer.valueOf(mixed);
                }
            });
        }
    }

    @Benchmark
    public void subscribeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Maybe<java.lang.Integer> maybe = state.source.subscribeOn(state.scheduler);
        blackhole.consume(maybe);
        java.lang.Integer result = maybe.blockingGet();
        blackhole.consume(result);
    }
}