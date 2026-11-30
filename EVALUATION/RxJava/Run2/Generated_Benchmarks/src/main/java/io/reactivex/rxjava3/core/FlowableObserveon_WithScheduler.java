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
public class FlowableObserveon_WithScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        //@Param({"10", "1000"})
        @Param({"10"})

        public int itemCount;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public java.util.concurrent.ExecutorService executor;
        public java.lang.Integer[] items;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            this.executor = java.util.concurrent.Executors.newSingleThreadExecutor();
            this.scheduler = io.reactivex.rxjava3.schedulers.Schedulers.from(this.executor);
            this.items = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                this.items[i] = i;
            }
            this.source = io.reactivex.rxjava3.core.Flowable.fromArray(this.items);
        }
    }

    @Benchmark
    public void observeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> observed = state.source.observeOn(state.scheduler);
        blackhole.consume(observed);
        observed.blockingSubscribe(blackhole::consume);
    }
}