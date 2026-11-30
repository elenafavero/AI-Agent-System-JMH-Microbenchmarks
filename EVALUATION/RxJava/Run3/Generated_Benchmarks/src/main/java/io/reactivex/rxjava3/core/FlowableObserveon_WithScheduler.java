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
public class FlowableObserveon_WithScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"16", "128"})
        public int prefetch;

        public io.reactivex.rxjava3.core.Scheduler scheduler;

        public java.util.concurrent.ExecutorService executor;

        public java.util.List<Integer> items;

        public io.reactivex.rxjava3.core.Flowable<Integer> source;

        public io.reactivex.rxjava3.core.Flowable<Integer> observed;

        @Setup
        public void setup() {
            executor = java.util.concurrent.Executors.newSingleThreadExecutor();
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.from(executor);
            items = new java.util.ArrayList<Integer>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                items.add(i);
            }
            source = io.reactivex.rxjava3.core.Flowable.fromIterable(items);
            observed = source.observeOn(scheduler, false, prefetch);
        }

        @org.openjdk.jmh.annotations.TearDown
        public void tearDown() {
            executor.shutdown();
        }
    }

    @Benchmark
    public void observeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.source);
        blackhole.consume(state.observed);
        state.observed.blockingSubscribe(blackhole::consume);
    }
}