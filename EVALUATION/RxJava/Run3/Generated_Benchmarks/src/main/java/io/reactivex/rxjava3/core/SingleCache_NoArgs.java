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
public class SingleCache_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int value;
        public io.reactivex.rxjava3.core.Single<java.lang.Integer> source;
        public io.reactivex.rxjava3.core.Single<java.lang.Integer> cached;

        @Setup(Level.Trial)
        public void setup() {
            value = itemCount;
            source = io.reactivex.rxjava3.core.Single.fromCallable(new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    int sum = 0;
                    for (int i = 0; i < itemCount; i++) {
                        sum += value + i;
                    }
                    return sum;
                }
            });
            cached = source.cache();
            java.lang.Integer primed = cached.blockingGet();
            if (primed.intValue() == 0) {
                throw new java.lang.IllegalStateException("Unexpected zero result");
            }
        }
    }

    @Benchmark
    public void cache(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer result = state.cached.blockingGet();
        blackhole.consume(state.cached);
        blackhole.consume(result);
    }
}