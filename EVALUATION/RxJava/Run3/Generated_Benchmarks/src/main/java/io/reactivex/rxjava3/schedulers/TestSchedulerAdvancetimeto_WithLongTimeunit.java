package io.reactivex.rxjava3.schedulers;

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
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class TestSchedulerAdvancetimeto_WithLongTimeunit {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public long taskCount;

        @Param({"1000", "100000"})
        public long targetTime;

        public io.reactivex.rxjava3.schedulers.TestScheduler scheduler;
        public java.util.concurrent.TimeUnit timeUnit;
        public long periodNanos;
        public int executedCount;

        @Setup(Level.Iteration)
        public void setup() {
            scheduler = new io.reactivex.rxjava3.schedulers.TestScheduler();
            timeUnit = java.util.concurrent.TimeUnit.NANOSECONDS;
            periodNanos = Math.max(1L, targetTime / Math.max(1L, taskCount));
            executedCount = 0;

            io.reactivex.rxjava3.core.Scheduler.Worker worker = scheduler.createWorker();
            for (long i = 1; i <= taskCount; i++) {
                final long scheduledIndex = i;
                worker.schedule(new java.lang.Runnable() {
                    @Override
                    public void run() {
                        executedCount += (int) (scheduledIndex & 1L);
                    }
                }, scheduledIndex * periodNanos, timeUnit);
            }
        }
    }

    @Benchmark
    public void advanceTimeTo(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.scheduler);
        blackhole.consume(state.timeUnit);
        blackhole.consume(state.periodNanos);
        blackhole.consume(state.targetTime);
        state.scheduler.advanceTimeTo(state.targetTime, state.timeUnit);
        blackhole.consume(state.executedCount);
        blackhole.consume(state.scheduler.now(state.timeUnit));
    }
}