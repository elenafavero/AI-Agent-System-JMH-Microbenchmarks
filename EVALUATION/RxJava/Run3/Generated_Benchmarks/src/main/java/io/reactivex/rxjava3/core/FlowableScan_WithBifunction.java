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
public class FlowableScan_WithBifunction {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer> accumulator;

        @Setup(Level.Trial)
        public void setup() {
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            accumulator = new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer a, java.lang.Integer b) {
                    return a + b;
                }
            };
        }
    }

    @Benchmark
    public void scan(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.source
            .scan(state.accumulator)
            .blockingForEach(new io.reactivex.rxjava3.functions.Consumer<java.lang.Integer>() {
                @Override
                public void accept(java.lang.Integer value) {
                    blackhole.consume(value);
                }
            });
    }
}