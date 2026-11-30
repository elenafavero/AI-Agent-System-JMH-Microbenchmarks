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
public class MaybeCache_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int value;

        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> source;

        @Setup(Level.Iteration)
        public void setup() {
            source = io.reactivex.rxjava3.core.Maybe.fromCallable(new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    return value;
                }
            });
        }
    }

    @Benchmark
    public void cache(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Maybe<java.lang.Integer> cached = state.source.cache();
        blackhole.consume(cached);

        java.lang.Integer first = cached.blockingGet();
        blackhole.consume(first);

        java.lang.Integer second = cached.blockingGet();
        blackhole.consume(second);
    }
}