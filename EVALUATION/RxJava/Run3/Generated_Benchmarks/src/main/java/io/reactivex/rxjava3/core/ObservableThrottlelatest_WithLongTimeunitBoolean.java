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
import org.openjdk.jmh.annotations.Timeout;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
@Timeout(time = 600, timeUnit = TimeUnit.SECONDS)
public class ObservableThrottlelatest_WithLongTimeunitBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "128", "1024", "65536"})
        public int itemCount;

        @Param({"1", "10", "100"})
        public long timeout;

        @Param({"true", "false"})
        public boolean emitLast;

        public java.util.concurrent.TimeUnit unit;
        public io.reactivex.rxjava3.schedulers.TestScheduler scheduler;
        public java.lang.Integer[] values;
        public long inputChecksum;

        @Setup(Level.Trial)
        public void setup() {
            unit = java.util.concurrent.TimeUnit.MILLISECONDS;
        }

        @Setup(Level.Iteration)
        public void reset() {
            scheduler = new io.reactivex.rxjava3.schedulers.TestScheduler();
            values = new java.lang.Integer[itemCount];
            inputChecksum = 0L;
            for (int i = 0; i < itemCount; i++) {
                java.lang.Integer value = java.lang.Integer.valueOf(i);
                values[i] = value;
                inputChecksum += value.intValue();
            }
        }
    }

    @State(Scope.Thread)
    public static class ObserverState {
        public org.openjdk.jmh.infra.Blackhole blackhole;
        public int consumedCount;
        public long consumedSum;
        public long completionCount;

        @Setup(Level.Invocation)
        public void reset() {
            consumedCount = 0;
            consumedSum = 0L;
            completionCount = 0L;
        }
    }

    @Benchmark
    public void throttleLatest(BenchmarkState state, ObserverState observerState, org.openjdk.jmh.infra.Blackhole blackhole) {
        observerState.blackhole = blackhole;

        io.reactivex.rxjava3.subjects.PublishSubject<java.lang.Integer> source = io.reactivex.rxjava3.subjects.PublishSubject.create();
        blackhole.consume(source);

        io.reactivex.rxjava3.observers.DisposableObserver<java.lang.Integer> observer =
                new io.reactivex.rxjava3.observers.DisposableObserver<java.lang.Integer>() {
                    @Override
                    public void onNext(java.lang.Integer value) {
                        observerState.consumedCount++;
                        observerState.consumedSum += value.intValue();
                        observerState.blackhole.consume(value);
                    }

                    @Override
                    public void onError(java.lang.Throwable e) {
                        throw new RuntimeException(e);
                    }

                    @Override
                    public void onComplete() {
                        observerState.completionCount++;
                    }
                };
        blackhole.consume(observer);

        io.reactivex.rxjava3.disposables.Disposable disposable =
                source.throttleLatest(state.timeout, state.unit, state.scheduler, state.emitLast)
                        .subscribeWith(observer);
        blackhole.consume(disposable);

        for (int i = 0; i < state.itemCount; i++) {
            java.lang.Integer value = state.values[i];
            blackhole.consume(value);
            source.onNext(value);
            state.scheduler.advanceTimeBy(state.timeout, state.unit);
        }

        source.onComplete();
        state.scheduler.triggerActions();

        blackhole.consume(observerState.consumedCount);
        blackhole.consume(observerState.consumedSum);
        blackhole.consume(observerState.completionCount);
        blackhole.consume(state.inputChecksum);
    }
}