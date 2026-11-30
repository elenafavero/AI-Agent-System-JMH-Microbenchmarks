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
public class CompletableTimeout_WithLongTimeunitCompletablesource {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "10"})
        public long timeout;

        @Param({"MILLISECONDS", "SECONDS"})
        public String timeUnitName;

        @Param({"10", "100"})
        public int fallbackItemCount;

        public java.util.concurrent.TimeUnit unit;
        public io.reactivex.rxjava3.core.Completable source;
        public io.reactivex.rxjava3.core.CompletableSource fallback;
        public io.reactivex.rxjava3.schedulers.TestScheduler scheduler;
        public int[] fallbackData;
        public volatile int fallbackResult;
        public volatile int fallbackRuns;
        public io.reactivex.rxjava3.core.Completable timed;
        public volatile boolean completed;
        public volatile java.lang.Throwable error;
        public io.reactivex.rxjava3.disposables.Disposable disposable;

        @Setup(Level.Iteration)
        public void setup() {
            unit = java.util.concurrent.TimeUnit.valueOf(timeUnitName);

            fallbackData = new int[fallbackItemCount];
            for (int i = 0; i < fallbackItemCount; i++) {
                fallbackData[i] = (i + 1) * 31 + (int) timeout;
            }

            source = io.reactivex.rxjava3.core.Completable.never();

            fallback = io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    int acc = 1;
                    int[] data = fallbackData;
                    for (int i = 0; i < data.length; i++) {
                        acc = acc * 31 + data[i] + i;
                    }
                    fallbackResult = acc;
                    fallbackRuns++;
                }
            });
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            scheduler = new io.reactivex.rxjava3.schedulers.TestScheduler();
            timed = source.timeout(timeout, unit, scheduler, fallback);
            fallbackResult = 0;
            fallbackRuns = 0;
            completed = false;
            error = null;
            disposable = null;
        }
    }

    @Benchmark
    public void timeout(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.CompletableObserver observer = new io.reactivex.rxjava3.core.CompletableObserver() {
            @Override
            public void onSubscribe(io.reactivex.rxjava3.disposables.Disposable d) {
                state.disposable = d;
            }

            @Override
            public void onComplete() {
                state.completed = true;
            }

            @Override
            public void onError(java.lang.Throwable e) {
                state.error = e;
            }
        };

        blackhole.consume(state.timed);
        blackhole.consume(state.scheduler);
        blackhole.consume(state.fallbackData);
        blackhole.consume(observer);

        state.timed.subscribe(observer);
        state.scheduler.advanceTimeBy(state.timeout, state.unit);

        blackhole.consume(state.disposable);
        blackhole.consume(state.completed);
        blackhole.consume(state.error);
        blackhole.consume(state.fallbackRuns);
        blackhole.consume(state.fallbackResult);

        if (state.error != null) {
            throw new RuntimeException(state.error);
        }
    }
}