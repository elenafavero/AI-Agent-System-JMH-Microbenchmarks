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
public class SingleTimeout_WithLongTimeunit {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "10", "100"})
        public long timeout;

        @Param({"1", "100"})
        public int value;

        public java.util.concurrent.TimeUnit unit;
        public io.reactivex.rxjava3.core.Single<java.lang.Integer> source;

        @Setup
        public void setup() {
            unit = java.util.concurrent.TimeUnit.DAYS;
            source = io.reactivex.rxjava3.core.Single.just(value);
        }
    }

    @Benchmark
    public void timeout(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Single<java.lang.Integer> timed = state.source.timeout(state.timeout, state.unit);
        blackhole.consume(state.source);
        blackhole.consume(state.unit);
        blackhole.consume(timed);
        java.lang.Integer result = timed.blockingGet();
        blackhole.consume(result);
    }
}