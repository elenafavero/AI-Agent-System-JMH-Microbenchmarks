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
public class SingleObserveon_WithScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;

        public java.util.concurrent.ExecutorService executor;

        public io.reactivex.rxjava3.core.Scheduler scheduler;

        public java.util.List<java.lang.Integer> items;

        public io.reactivex.rxjava3.core.Single<java.lang.Integer> source;

        public io.reactivex.rxjava3.core.Single<java.lang.Integer> observed;

        @Setup
        public void setup() {
            baseValue = 1;
            executor = java.util.concurrent.Executors.newSingleThreadExecutor();
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.from(executor);
            items = new java.util.ArrayList<java.lang.Integer>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                items.add(baseValue + i);
            }
            source = io.reactivex.rxjava3.core.Single.fromCallable(new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    int sum = 0;
                    for (java.lang.Integer v : items) {
                        sum += v.intValue();
                    }
                    return sum;
                }
            });
            observed = source.observeOn(scheduler);
        }
    }

    @Benchmark
    public void observeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.scheduler);
        blackhole.consume(state.items);
        blackhole.consume(state.source);
        blackhole.consume(state.observed);
        blackhole.consume(state.observed.blockingGet());
    }
}