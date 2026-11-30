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
public class SchedulersFrom_WithExecutor {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "4"})
        public int executorSize;

        @Param({"10", "100"})
        public int work;

        public java.util.concurrent.ExecutorService executor;
        public java.util.concurrent.Executor executorView;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public int inputValue;
        public int[] values;

        @Setup(Level.Trial)
        public void setup() {
            executor = java.util.concurrent.Executors.newFixedThreadPool(executorSize);
            executorView = executor;
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.from(executorView);
            inputValue = executorSize * 17 + work;
            values = new int[work];
            for (int i = 0; i < work; i++) {
                values[i] = i + inputValue;
            }
        }

        @org.openjdk.jmh.annotations.TearDown(Level.Trial)
        public void tearDown() {
            executor.shutdownNow();
        }
    }

    @Benchmark
    public void fromExecutor(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws InterruptedException {
        java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(state.work);
        java.util.concurrent.atomic.AtomicInteger accumulator = new java.util.concurrent.atomic.AtomicInteger(state.inputValue);

        blackhole.consume(state.scheduler);

        for (int i = 0; i < state.values.length; i++) {
            final int value = state.values[i];
            io.reactivex.rxjava3.disposables.Disposable disposable = state.scheduler.scheduleDirect(new java.lang.Runnable() {
                @Override
                public void run() {
                    int result = accumulator.addAndGet(value * 31 + 1);
                    blackhole.consume(result);
                    latch.countDown();
                }
            });
            blackhole.consume(disposable);
        }

        latch.await();

        blackhole.consume(accumulator.get());
    }
}