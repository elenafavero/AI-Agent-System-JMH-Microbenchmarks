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
public class SchedulerScheduledirect_WithRunnable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"computation", "single"})
        public String schedulerType;

        @Param({"10", "100"})
        public int workTokens;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public java.lang.Runnable runnable;
        public int sink;

        @Setup
        public void setup() {
            if ("single".equals(schedulerType)) {
                scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
            } else {
                scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
            }

            runnable = new java.lang.Runnable() {
                @Override
                public void run() {
                    int v = sink;
                    for (int i = 0; i < workTokens; i++) {
                        v = v * 31 + i;
                    }
                    sink = v;
                }
            };
        }
    }

    @Benchmark
    public void scheduleDirect(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.disposables.Disposable disposable = state.scheduler.scheduleDirect(state.runnable);
        blackhole.consume(disposable);
        while (!disposable.isDisposed()) {
            java.lang.Thread.yield();
        }
        blackhole.consume(state.sink);
    }
}