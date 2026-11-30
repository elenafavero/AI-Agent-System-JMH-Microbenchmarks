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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class ObservableSubscribeon_WithScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public java.util.List<java.lang.Integer> items;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public java.util.concurrent.CountDownLatch latch;
        public java.util.concurrent.atomic.AtomicInteger remaining;
        public java.util.concurrent.atomic.AtomicInteger sum;
        public java.util.concurrent.atomic.AtomicReference<java.lang.Throwable> error;

        @Setup(Level.Trial)
        public void setup() {
            this.scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
            this.items = new java.util.ArrayList<java.lang.Integer>(this.itemCount);
            for (int i = 0; i < this.itemCount; i++) {
                this.items.add(java.lang.Integer.valueOf(i + 1));
            }
            this.source = io.reactivex.rxjava3.core.Observable.fromIterable(this.items);
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            this.latch = new java.util.concurrent.CountDownLatch(1);
            this.remaining = new java.util.concurrent.atomic.AtomicInteger(this.itemCount);
            this.sum = new java.util.concurrent.atomic.AtomicInteger();
            this.error = new java.util.concurrent.atomic.AtomicReference<java.lang.Throwable>();
        }
    }

    @Benchmark
    public void subscribeOn(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) throws java.lang.InterruptedException {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> subscribed = state.source.subscribeOn(state.scheduler);
        blackhole.consume(subscribed);

        io.reactivex.rxjava3.disposables.Disposable disposable = subscribed.subscribe(
            new io.reactivex.rxjava3.functions.Consumer<java.lang.Integer>() {
                @Override
                public void accept(java.lang.Integer value) {
                    blackhole.consume(value);
                    state.sum.addAndGet(value.intValue());
                    state.remaining.decrementAndGet();
                }
            },
            new io.reactivex.rxjava3.functions.Consumer<java.lang.Throwable>() {
                @Override
                public void accept(java.lang.Throwable throwable) {
                    state.error.set(throwable);
                    state.latch.countDown();
                }
            },
            new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    state.latch.countDown();
                }
            }
        );
        blackhole.consume(disposable);

        state.latch.await();

        java.lang.Throwable failure = state.error.get();
        blackhole.consume(failure);
        if (failure != null) {
            throw new java.lang.IllegalStateException("Unexpected error", failure);
        }

        int remaining = state.remaining.get();
        blackhole.consume(remaining);
        if (remaining != 0) {
            throw new java.lang.IllegalStateException("Unexpected remaining count: " + remaining);
        }

        int observedSum = state.sum.get();
        blackhole.consume(observedSum);
        if (observedSum == 0) {
            throw new java.lang.IllegalStateException("No work observed");
        }
    }
}