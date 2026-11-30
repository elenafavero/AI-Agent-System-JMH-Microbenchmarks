package io.reactivex.rxjava3.schedulers;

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
public class SchedulersTrampoline_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "100", "10000"})
        public int itemCount;

        public int inputValue;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Scheduler.Worker worker;
        public java.lang.Runnable directRunnable;
        public java.lang.Runnable workerRunnable;
        public volatile int directResult;
        public volatile int workerResult;
        public org.openjdk.jmh.infra.Blackhole blackhole;

        @Setup
        public void setup() {
            inputValue = 1;
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.trampoline();
            worker = scheduler.createWorker();

            directRunnable = new java.lang.Runnable() {
                @Override
                public void run() {
                    int local = inputValue;
                    org.openjdk.jmh.infra.Blackhole bh = blackhole;
                    for (int i = 0; i < itemCount; i++) {
                        local = (local * 31) + i;
                        bh.consume(local);
                    }
                    directResult = local;
                    bh.consume(directResult);
                }
            };

            workerRunnable = new java.lang.Runnable() {
                @Override
                public void run() {
                    int local = inputValue;
                    org.openjdk.jmh.infra.Blackhole bh = blackhole;
                    for (int i = 0; i < itemCount; i++) {
                        local = (local * 31) + i;
                        bh.consume(local);
                    }
                    workerResult = local;
                    bh.consume(workerResult);
                }
            };
        }
    }

    @Benchmark
    public void trampolineScheduleDirect(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.blackhole = blackhole;
        io.reactivex.rxjava3.disposables.Disposable disposable = state.scheduler.scheduleDirect(state.directRunnable);
        blackhole.consume(disposable);
        blackhole.consume(state.directResult);
    }

    @Benchmark
    public void trampolineWorkerSchedule(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.blackhole = blackhole;
        io.reactivex.rxjava3.disposables.Disposable disposable = state.worker.schedule(state.workerRunnable);
        blackhole.consume(disposable);
        blackhole.consume(state.workerResult);
    }
}