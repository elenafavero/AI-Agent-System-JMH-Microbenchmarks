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
public class ObservableScan_WithBifunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int[] values;
        public io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer> accumulator;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            values = new int[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }
            accumulator = new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer a, java.lang.Integer b) {
                    return a + b;
                }
            };
            source = io.reactivex.rxjava3.core.Observable.fromArray(toBoxedArray(values));
        }

        private java.lang.Integer[] toBoxedArray(int[] input) {
            java.lang.Integer[] result = new java.lang.Integer[input.length];
            for (int i = 0; i < input.length; i++) {
                result[i] = input[i];
            }
            return result;
        }
    }

    @Benchmark
    public void scan(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> observable = state.source.scan(state.accumulator);
        blackhole.consume(observable);
        java.util.List<java.lang.Integer> result = observable.toList().blockingGet();
        blackhole.consume(result);
        for (java.lang.Integer item : result) {
            blackhole.consume(item);
        }
    }
}