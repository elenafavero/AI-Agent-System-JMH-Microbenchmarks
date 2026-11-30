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
public class ObservableCombinelatestarray_WithObservablesourcearrayFunctionInt {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"4", "16"})
        public int sourceCount;

        @Param({"32", "256"})
        public int itemCount;

        @Param({"16", "128"})
        public int bufferSize;

        public io.reactivex.rxjava3.core.ObservableSource[] sources;
        public io.reactivex.rxjava3.functions.Function<java.lang.Object[], java.lang.Integer> combiner;

        @Setup(Level.Trial)
        public void setup() {
            sources = new io.reactivex.rxjava3.core.ObservableSource[sourceCount];
            for (int i = 0; i < sourceCount; i++) {
                java.lang.Integer[] values = new java.lang.Integer[itemCount];
                int base = (i + 1) * 1000;
                for (int j = 0; j < itemCount; j++) {
                    values[j] = base + j;
                }
                sources[i] = io.reactivex.rxjava3.core.Observable.fromArray(values);
            }
            combiner = new io.reactivex.rxjava3.functions.Function<java.lang.Object[], java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Object[] objects) {
                    int sum = 0;
                    for (java.lang.Object object : objects) {
                        sum += ((java.lang.Integer) object).intValue();
                    }
                    return sum;
                }
            };
        }
    }

    @Benchmark
    public void combineLatestArray(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> observable =
                io.reactivex.rxjava3.core.Observable.combineLatestArray(
                        state.sources,
                        state.combiner,
                        state.bufferSize
                );
        blackhole.consume(observable);
        java.util.List<java.lang.Integer> result = observable.toList().blockingGet();
        blackhole.consume(result);
        for (java.lang.Integer value : result) {
            blackhole.consume(value);
        }
    }
}