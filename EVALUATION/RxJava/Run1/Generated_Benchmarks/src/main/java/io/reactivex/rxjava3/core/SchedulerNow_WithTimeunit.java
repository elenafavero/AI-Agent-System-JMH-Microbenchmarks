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

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class SchedulerNow_WithTimeunit {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"NANOSECONDS", "MILLISECONDS"})
        public String timeUnitName;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public java.util.concurrent.TimeUnit timeUnit;

        @Setup(Level.Trial)
        public void setup() {
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
            timeUnit = java.util.concurrent.TimeUnit.valueOf(timeUnitName);
        }
    }

    @Benchmark
    public void now(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.scheduler);
        blackhole.consume(state.timeUnit);
        long result = state.scheduler.now(state.timeUnit);
        blackhole.consume(result);
    }
}