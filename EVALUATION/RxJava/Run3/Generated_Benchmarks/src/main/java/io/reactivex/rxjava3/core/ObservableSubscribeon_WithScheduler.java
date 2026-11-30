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

        public java.lang.Integer[] boxedValues;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            boxedValues = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                boxedValues[i] = java.lang.Integer.valueOf(i + 1);
            }
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
            source = io.reactivex.rxjava3.core.Observable.fromArray(boxedValues);
        }
    }

    @Benchmark
    public void subscribeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> subscribed =
                state.source.subscribeOn(state.scheduler);
        blackhole.consume(subscribed);
        subscribed.blockingSubscribe(blackhole::consume);
    }
}