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
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class CompletableTimeout_WithLongTimeunitScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "100", "10000"})
        public int itemCount;

        @Param({"1", "10", "100"})
        public long timeout;

        public java.util.concurrent.ScheduledExecutorService executor;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Completable source;
        public io.reactivex.rxjava3.core.Completable timed;
        public io.reactivex.rxjava3.core.Completable baseline;
        public io.reactivex.rxjava3.core.Completable never;
        public io.reactivex.rxjava3.core.Completable timedNever;
        public int[] work;
        public long expectedSum;
        public java.util.concurrent.CountDownLatch completeLatch;
        public java.util.concurrent.CountDownLatch errorLatch;
        public java.util.concurrent.atomic.AtomicReference<java.lang.Throwable> errorRef;
        public java.util.concurrent.atomic.AtomicLong valueRef;

        @Setup(Level.Trial)
        public void setup() {
            executor = java.util.concurrent.Executors.newSingleThreadScheduledExecutor();
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.from(executor);

            work = new int[itemCount];
            long sum = 0L;
            for (int i = 0; i < itemCount; i++) {
                int v = i + 1;
                work[i] = v;
                sum += v;
            }
            expectedSum = sum;

            source = io.reactivex.rxjava3.core.Completable.fromRunnable(new java.lang.Runnable() {
                @Override
                public void run() {
                    long acc = 0L;
                    int[] a = work;
                    for (int i = 0; i < a.length; i++) {
                        acc += a[i];
                    }
                    valueRef.lazySet(acc);
                }
            });

            baseline = source;
            timed = source.timeout(timeout, java.util.concurrent.TimeUnit.MILLISECONDS, scheduler);
            never = io.reactivex.rxjava3.core.Completable.never();
            timedNever = never.timeout(timeout, java.util.concurrent.TimeUnit.MILLISECONDS, scheduler);
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            completeLatch = new java.util.concurrent.CountDownLatch(1);
            errorLatch = new java.util.concurrent.CountDownLatch(1);
            errorRef = new java.util.concurrent.atomic.AtomicReference<java.lang.Throwable>();
            valueRef = new java.util.concurrent.atomic.AtomicLong();
        }

        @TearDown(Level.Trial)
        public void tearDown() {
            executor.shutdownNow();
        }
    }

    @Benchmark
    public void baseline(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.InterruptedException {
        io.reactivex.rxjava3.disposables.Disposable disposable = state.baseline.subscribe(
            new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    state.completeLatch.countDown();
                }
            },
            new io.reactivex.rxjava3.functions.Consumer<java.lang.Throwable>() {
                @Override
                public void accept(java.lang.Throwable throwable) {
                    state.errorRef.lazySet(throwable);
                    state.errorLatch.countDown();
                }
            }
        );

        boolean completed = state.completeLatch.await(1L, java.util.concurrent.TimeUnit.SECONDS);
        java.lang.Throwable error = state.errorRef.get();
        long value = state.valueRef.get();

        blackhole.consume(disposable);
        blackhole.consume(completed);
        blackhole.consume(error);
        blackhole.consume(value);
        blackhole.consume(state.expectedSum);
        blackhole.consume(state.work);

        if (error != null) {
            throw new RuntimeException(error);
        }
        if (!completed) {
            throw new IllegalStateException("Completable did not complete");
        }
        if (value != state.expectedSum) {
            throw new IllegalStateException("Unexpected work result: " + value);
        }
    }

    @Benchmark
    public void timeoutExecution(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.InterruptedException {
        io.reactivex.rxjava3.disposables.Disposable disposable = state.timed.subscribe(
            new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    state.completeLatch.countDown();
                }
            },
            new io.reactivex.rxjava3.functions.Consumer<java.lang.Throwable>() {
                @Override
                public void accept(java.lang.Throwable throwable) {
                    state.errorRef.lazySet(throwable);
                    state.errorLatch.countDown();
                }
            }
        );

        boolean completed = state.completeLatch.await(1L, java.util.concurrent.TimeUnit.SECONDS);
        java.lang.Throwable error = state.errorRef.get();
        long value = state.valueRef.get();

        blackhole.consume(disposable);
        blackhole.consume(completed);
        blackhole.consume(error);
        blackhole.consume(value);
        blackhole.consume(state.expectedSum);
        blackhole.consume(state.scheduler);
        blackhole.consume(state.work);

        if (error != null) {
            throw new RuntimeException(error);
        }
        if (!completed) {
            throw new IllegalStateException("Timed Completable did not complete");
        }
        if (value != state.expectedSum) {
            throw new IllegalStateException("Unexpected work result: " + value);
        }
    }

    @Benchmark
    public void timeoutFires(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.InterruptedException {
        io.reactivex.rxjava3.disposables.Disposable disposable = state.timedNever.subscribe(
            new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    state.completeLatch.countDown();
                }
            },
            new io.reactivex.rxjava3.functions.Consumer<java.lang.Throwable>() {
                @Override
                public void accept(java.lang.Throwable throwable) {
                    state.errorRef.lazySet(throwable);
                    state.errorLatch.countDown();
                }
            }
        );

        boolean errored = state.errorLatch.await(state.timeout + 1000L, java.util.concurrent.TimeUnit.MILLISECONDS);
        java.lang.Throwable error = state.errorRef.get();

        blackhole.consume(disposable);
        blackhole.consume(errored);
        blackhole.consume(error);
        blackhole.consume(state.timedNever);
        blackhole.consume(state.scheduler);

        if (!errored) {
            throw new IllegalStateException("Timeout did not fire");
        }
        if (!(error instanceof java.util.concurrent.TimeoutException)) {
            throw new IllegalStateException("Unexpected error: " + error);
        }
    }
}