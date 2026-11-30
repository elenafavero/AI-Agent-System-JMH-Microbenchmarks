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
public class CompletableFromcallable_WithCallable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int work;

        public java.util.concurrent.Callable<java.lang.Object> callable;
        public java.util.concurrent.atomic.AtomicLong observedSum;
        public int inputOffset;

        @Setup
        public void setup() {
            observedSum = new java.util.concurrent.atomic.AtomicLong();
            inputOffset = 1;
            callable = new java.util.concurrent.Callable<java.lang.Object>() {
                @Override
                public java.lang.Object call() {
                    long sum = 0L;
                    for (int i = 0; i < work; i++) {
                        sum += i + inputOffset;
                    }
                    observedSum.lazySet(sum);
                    return java.lang.Long.valueOf(sum);
                }
            };
        }
    }

    @Benchmark
    public void fromCallable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.fromCallable(state.callable);
        blackhole.consume(completable);
        completable.blockingAwait();
        blackhole.consume(state.observedSum.get());
        blackhole.consume(state.callable);
        blackhole.consume(state.work);
        blackhole.consume(state.inputOffset);
    }
}