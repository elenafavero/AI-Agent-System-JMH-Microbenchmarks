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
public class MaybeSubscribeon_WithScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        public int[] values;
        public int seedValue;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            this.scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
            this.seedValue = 17;
            this.values = new int[itemCount];
            for (int i = 0; i < itemCount; i++) {
                this.values[i] = seedValue + i;
            }
            this.source = io.reactivex.rxjava3.core.Maybe.fromCallable(new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    int sum = 0;
                    int mix = seedValue;
                    int[] localValues = values;
                    for (int i = 0; i < localValues.length; i++) {
                        int v = localValues[i];
                        sum += v;
                        mix = mix * 31 + (v ^ (v >>> 1));
                    }
                    return java.lang.Integer.valueOf(sum ^ mix);
                }
            });
        }
    }

    @Benchmark
    public void subscribeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Maybe<java.lang.Integer> subscribed = state.source.subscribeOn(state.scheduler);
        blackhole.consume(subscribed);
        java.lang.Integer result = subscribed.blockingGet();
        blackhole.consume(result);
    }
}