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
        @Param({"10", "1000"})
        public int work;

        public int seed;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public int[] data;
        public io.reactivex.rxjava3.core.Completable source;

        @Setup
        public void setup() {
            this.seed = work + 17;
            this.scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
            this.data = new int[work];
            int value = this.seed;
            for (int i = 0; i < this.data.length; i++) {
                value = value * 1664525 + 1013904223;
                this.data[i] = value;
            }
            this.source = io.reactivex.rxjava3.core.Completable.fromAction(
                new io.reactivex.rxjava3.functions.Action() {
                    @Override
                    public void run() {
                        int acc = seed;
                        int[] localData = data;
                        for (int i = 0; i < localData.length; i++) {
                            acc = (acc * 31) ^ (localData[i] + i);
                        }
                        seed = acc;
                    }
                }
            );
        }
    }

    @Benchmark
    public void subscribeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Completable subscribed = state.source.subscribeOn(state.scheduler);
        blackhole.consume(state.source);
        blackhole.consume(subscribed);
        subscribed.blockingAwait();
        blackhole.consume(state.seed);
    }
}