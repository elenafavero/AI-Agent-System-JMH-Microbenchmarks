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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class TestSchedulerTriggeractions_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int actionCount;

        @Param({"1", "10"})
        public int periodStepNanos;

        public io.reactivex.rxjava3.schedulers.TestScheduler scheduler;
        public int consumedCount;
        public int stride;

        @Setup(Level.Invocation)
        public void setup() {
            scheduler = new io.reactivex.rxjava3.schedulers.TestScheduler();
            consumedCount = 0;
            stride = Math.max(1, actionCount / 4);

            for (int i = 0; i < actionCount; i++) {
                final int index = i;
                scheduler.scheduleDirect(new java.lang.Runnable() {
                    @Override
                    public void run() {
                        consumedCount += (index % stride) + 1;
                    }
                }, (long) (i + 1) * periodStepNanos, java.util.concurrent.TimeUnit.NANOSECONDS);
            }
        }
    }

    @Benchmark
    public void triggerActions(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.scheduler);
        state.scheduler.triggerActions();
        blackhole.consume(state.consumedCount);
        blackhole.consume(state.scheduler.now(java.util.concurrent.TimeUnit.NANOSECONDS));
    }
}