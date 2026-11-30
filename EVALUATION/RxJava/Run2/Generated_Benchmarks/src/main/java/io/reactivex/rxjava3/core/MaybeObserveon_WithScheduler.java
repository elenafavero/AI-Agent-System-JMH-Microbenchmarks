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
public class MaybeObserveon_WithScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "1024"})
        public int value;

        @Param({"single", "computation"})
        public String schedulerType;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public java.util.concurrent.ExecutorService executor;
        public io.reactivex.rxjava3.core.Maybe<Integer> source;
        public io.reactivex.rxjava3.core.Maybe<Integer> observed;

        @Setup(Level.Trial)
        public void setup() {
            source = io.reactivex.rxjava3.core.Maybe.just(java.lang.Integer.valueOf(value));
            if ("single".equals(schedulerType)) {
                executor = java.util.concurrent.Executors.newSingleThreadExecutor();
                scheduler = io.reactivex.rxjava3.schedulers.Schedulers.from(executor);
            } else {
                scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
            }
            observed = source.observeOn(scheduler);
        }

        @org.openjdk.jmh.annotations.TearDown(Level.Trial)
        public void tearDown() {
            if (executor != null) {
                executor.shutdown();
            }
        }
    }

    @Benchmark
    public void observeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Maybe<Integer> observed = state.observed;
        blackhole.consume(observed);
        java.lang.Integer result = observed.blockingGet();
        blackhole.consume(result);
    }
}