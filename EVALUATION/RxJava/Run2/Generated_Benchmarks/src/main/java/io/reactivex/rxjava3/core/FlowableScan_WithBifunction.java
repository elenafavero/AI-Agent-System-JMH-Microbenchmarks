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

        public java.lang.Integer[] values;
        public io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer> accumulator;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public int valueOffset;

        @Setup(Level.Trial)
        public void setup() {
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + valueOffset + 1;
            }
            accumulator = new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer a, java.lang.Integer b) {
                    return a + b;
                }
            };
            source = io.reactivex.rxjava3.core.Flowable.fromArray(values);
        }
    }

    @Benchmark
    public void scan(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> scanned = state.source.scan(state.accumulator);
        blackhole.consume(scanned);
        scanned.blockingSubscribe(blackhole::consume);
    }
}