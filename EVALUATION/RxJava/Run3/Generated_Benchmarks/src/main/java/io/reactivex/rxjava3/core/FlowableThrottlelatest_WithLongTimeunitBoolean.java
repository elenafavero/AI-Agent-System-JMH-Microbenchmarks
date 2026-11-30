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
public class FlowableThrottlelatest_WithLongTimeunitBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"1", "10"})
        public long timeout;

        @Param({"true", "false"})
        public boolean emitLast;

        public java.util.concurrent.TimeUnit unit;
        public java.lang.Integer[] items;

        @Setup(Level.Trial)
        public void setup() {
            unit = java.util.concurrent.TimeUnit.NANOSECONDS;
            items = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                items[i] = i + 1;
            }
        }
    }

    @Benchmark
    public void throttleLatest(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source =
                io.reactivex.rxjava3.core.Flowable.fromArray(state.items);
        blackhole.consume(source);

        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> throttled =
                source.throttleLatest(state.timeout, state.unit, state.emitLast);
        blackhole.consume(throttled);

        java.util.List<java.lang.Integer> result = throttled.toList().blockingGet();
        blackhole.consume(result);

        for (java.lang.Integer value : result) {
            blackhole.consume(value);
        }
    }
}