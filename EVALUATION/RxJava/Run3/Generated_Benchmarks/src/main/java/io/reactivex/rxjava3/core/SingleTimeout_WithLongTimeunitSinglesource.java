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
public class SingleTimeout_WithLongTimeunitSinglesource {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "10", "100"})
        public long timeout;

        @Param({"1", "100"})
        public int value;

        @Param({"10", "100", "1000"})
        public int itemCount;

        public java.util.concurrent.TimeUnit unit;
        public io.reactivex.rxjava3.core.Single<java.lang.Integer> source;
        public io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer> fallback;
        public io.reactivex.rxjava3.schedulers.TestScheduler scheduler;
        public java.util.concurrent.CountDownLatch latch;
        public java.util.concurrent.atomic.AtomicInteger remaining;
        public java.util.concurrent.atomic.AtomicInteger sum;

        @Setup
        public void setup() {
            unit = java.util.concurrent.TimeUnit.MILLISECONDS;
            scheduler = new io.reactivex.rxjava3.schedulers.TestScheduler();
            remaining = new java.util.concurrent.atomic.AtomicInteger();
            sum = new java.util.concurrent.atomic.AtomicInteger();
            source = io.reactivex.rxjava3.core.Single.never();
            fallback = io.reactivex.rxjava3.core.Single.fromCallable(new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    int current = remaining.decrementAndGet();
                    int produced = value + current;
                    sum.addAndGet(produced);
                    if (current == 0) {
                        latch.countDown();
                    }
                    return produced;
                }
            });
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.InterruptedException {
        state.remaining.set(state.itemCount);
        state.sum.set(0);
        state.latch = new java.util.concurrent.CountDownLatch(1);

        for (int i = 0; i < state.itemCount; i++) {
            io.reactivex.rxjava3.core.Single<java.lang.Integer> result =
                    state.source.timeout(state.timeout, state.unit, state.scheduler, state.fallback);
            blackhole.consume(result);
            result.subscribe(new io.reactivex.rxjava3.core.SingleObserver<java.lang.Integer>() {
                @Override
                public void onSubscribe(io.reactivex.rxjava3.disposables.Disposable d) {
                    blackhole.consume(d);
                }

                @Override
                public void onSuccess(java.lang.Integer t) {
                    blackhole.consume(t);
                }

                @Override
                public void onError(java.lang.Throwable e) {
                    throw new java.lang.RuntimeException(e);
                }
            });
        }

        state.scheduler.advanceTimeBy(state.timeout, state.unit);
        state.latch.await();
        blackhole.consume(state.sum.get());
        blackhole.consume(state.remaining.get());
    }
}