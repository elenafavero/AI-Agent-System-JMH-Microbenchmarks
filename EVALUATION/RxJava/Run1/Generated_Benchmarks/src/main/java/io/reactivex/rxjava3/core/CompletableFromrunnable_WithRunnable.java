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
public class CompletableFromrunnable_WithRunnable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int work;

        public java.lang.Runnable runnable;

        @Setup
        public void setup() {
            runnable = new java.lang.Runnable() {
                @Override
                public void run() {
                    int acc = 0;
                    for (int i = 0; i < work; i++) {
                        acc += (i * 31) ^ (work - i);
                    }
                    if (acc == java.lang.Integer.MIN_VALUE) {
                        throw new java.lang.IllegalStateException();
                    }
                }
            };
        }
    }

    @Benchmark
    public void fromRunnable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.fromRunnable(state.runnable);
        blackhole.consume(completable);
        completable.blockingAwait();
    }
}