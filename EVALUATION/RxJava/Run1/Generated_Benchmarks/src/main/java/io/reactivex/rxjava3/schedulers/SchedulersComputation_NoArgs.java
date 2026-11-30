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
public class SchedulersComputation_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int taskCount;

        @Param({"1", "1000"})
        public int delayNanos;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public java.lang.Runnable[] tasks;
        public java.util.concurrent.atomic.AtomicInteger executedCount;
        public java.util.concurrent.atomic.AtomicInteger completedCount;
        public java.util.concurrent.CountDownLatch completionLatch;

        @Setup
        public void setup() {
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
            executedCount = new java.util.concurrent.atomic.AtomicInteger();
            completedCount = new java.util.concurrent.atomic.AtomicInteger();
            completionLatch = new java.util.concurrent.CountDownLatch(taskCount);
            tasks = new java.lang.Runnable[taskCount];

            for (int i = 0; i < taskCount; i++) {
                final int index = i;
                tasks[i] = new java.lang.Runnable() {
                    @Override
                    public void run() {
                        int v = executedCount.addAndGet(index + 1);
                        if (v >= 0) {
                            completedCount.incrementAndGet();
                        }
                        completionLatch.countDown();
                    }
                };
            }
        }
    }

    @Benchmark
    public void computation(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) throws InterruptedException {
        io.reactivex.rxjava3.core.Scheduler scheduler = state.scheduler;
        blackhole.consume(scheduler);

        state.executedCount.set(0);
        state.completedCount.set(0);
        state.completionLatch = new java.util.concurrent.CountDownLatch(state.taskCount);

        io.reactivex.rxjava3.core.Scheduler.Worker worker = scheduler.createWorker();
        blackhole.consume(worker);

        for (int i = 0; i < state.taskCount; i++) {
            io.reactivex.rxjava3.disposables.Disposable disposable =
                worker.schedule(state.tasks[i], state.delayNanos, java.util.concurrent.TimeUnit.NANOSECONDS);
            blackhole.consume(disposable);
        }

        state.completionLatch.await();

        int executed = state.executedCount.get();
        int completed = state.completedCount.get();

        blackhole.consume(executed);
        blackhole.consume(completed);

        worker.dispose();
        blackhole.consume(worker);
    }
}