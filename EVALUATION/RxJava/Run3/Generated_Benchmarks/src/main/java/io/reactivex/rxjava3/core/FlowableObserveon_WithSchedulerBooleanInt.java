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
public class FlowableObserveon_WithSchedulerBooleanInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"false", "true"})
        public boolean delayError;

        @Param({"16", "128"})
        public int bufferSize;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public java.util.List<java.lang.Integer> items;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public org.reactivestreams.Subscriber<java.lang.Integer> subscriber;

        @Setup(Level.Trial)
        public void setup() {
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
        }

        @Setup(Level.Iteration)
        public void setupItems() {
            items = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                items.add(i + 1);
            }
            source = io.reactivex.rxjava3.core.Flowable.fromIterable(items);
        }
    }

    @Benchmark
    public void observeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> observed =
                state.source.observeOn(state.scheduler, state.delayError, state.bufferSize);
        blackhole.consume(observed);
        observed.blockingSubscribe(blackhole::consume);
    }
}