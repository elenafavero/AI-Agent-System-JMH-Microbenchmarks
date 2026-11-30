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
public class CompletableSubscribeon_WithScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int taskCount;

        @Param({"32", "256"})
        public int work;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Completable source;
        public io.reactivex.rxjava3.core.Completable baseline;
        public io.reactivex.rxjava3.core.Completable subscribeOnCompletable;
        public java.util.concurrent.CountDownLatch completionLatch;
        public java.util.concurrent.atomic.AtomicLong result;
        public java.util.concurrent.atomic.AtomicReference<java.lang.Throwable> error;

        @Setup
        public void setup() {
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
            result = new java.util.concurrent.atomic.AtomicLong();
            error = new java.util.concurrent.atomic.AtomicReference<java.lang.Throwable>();

            source = io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    long sum = 0L;
                    int localTaskCount = taskCount;
                    int localWork = work;
                    for (int i = 0; i < localTaskCount; i++) {
                        long value = i + 1L;
                        for (int j = 0; j < localWork; j++) {
                            sum += ((value * 0x9E3779B97F4A7C15L) ^ (j + sum));
                            sum = java.lang.Long.rotateLeft(sum, 13) ^ (sum >>> 7);
                        }
                    }
                    result.lazySet(sum);
                }
            });

            baseline = io.reactivex.rxjava3.core.Completable.create(new io.reactivex.rxjava3.core.CompletableOnSubscribe() {
                @Override
                public void subscribe(final io.reactivex.rxjava3.core.CompletableEmitter emitter) throws java.lang.Throwable {
                    final io.reactivex.rxjava3.core.Scheduler.Worker worker = scheduler.createWorker();
                    emitter.setDisposable(worker);
                    worker.schedule(new java.lang.Runnable() {
                        @Override
                        public void run() {
                            try {
                                source.blockingAwait();
                                emitter.onComplete();
                            } catch (java.lang.Throwable ex) {
                                emitter.onError(ex);
                            }
                        }
                    });
                }
            });

            subscribeOnCompletable = source.subscribeOn(scheduler);
            completionLatch = new java.util.concurrent.CountDownLatch(1);
        }
    }

    @Benchmark
    public void subscribeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.InterruptedException {
        state.error.set(null);
        state.completionLatch = new java.util.concurrent.CountDownLatch(1);

        io.reactivex.rxjava3.disposables.Disposable disposable = state.subscribeOnCompletable.subscribe(
            new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    state.completionLatch.countDown();
                }
            },
            new io.reactivex.rxjava3.functions.Consumer<java.lang.Throwable>() {
                @Override
                public void accept(java.lang.Throwable throwable) {
                    state.error.set(throwable);
                    state.completionLatch.countDown();
                }
            }
        );

        blackhole.consume(state.subscribeOnCompletable);
        blackhole.consume(disposable);
        state.completionLatch.await();
        blackhole.consume(state.result.get());

        java.lang.Throwable ex = state.error.get();
        blackhole.consume(ex);
        if (ex != null) {
            throw new java.lang.RuntimeException(ex);
        }
    }

    @Benchmark
    public void baseline(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.InterruptedException {
        state.error.set(null);
        state.completionLatch = new java.util.concurrent.CountDownLatch(1);

        io.reactivex.rxjava3.disposables.Disposable disposable = state.baseline.subscribe(
            new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    state.completionLatch.countDown();
                }
            },
            new io.reactivex.rxjava3.functions.Consumer<java.lang.Throwable>() {
                @Override
                public void accept(java.lang.Throwable throwable) {
                    state.error.set(throwable);
                    state.completionLatch.countDown();
                }
            }
        );

        blackhole.consume(state.baseline);
        blackhole.consume(disposable);
        state.completionLatch.await();
        blackhole.consume(state.result.get());

        java.lang.Throwable ex = state.error.get();
        blackhole.consume(ex);
        if (ex != null) {
            throw new java.lang.RuntimeException(ex);
        }
    }
}