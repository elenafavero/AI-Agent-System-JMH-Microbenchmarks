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
public class CompletableAndthen_WithSinglesource {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;
        public java.util.List<Integer> values;
        public io.reactivex.rxjava3.core.Completable completable;
        public io.reactivex.rxjava3.core.SingleSource<java.util.List<Integer>> next;

        @Setup
        public void setup() {
            baseValue = 7;
            values = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                values.add(baseValue + i);
            }
            completable = io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    int sum = 0;
                    for (Integer v : values) {
                        sum += v;
                    }
                    if (sum == java.lang.Integer.MIN_VALUE) {
                        throw new IllegalStateException();
                    }
                }
            });
            next = io.reactivex.rxjava3.core.Single.fromCallable(new java.util.concurrent.Callable<java.util.List<Integer>>() {
                @Override
                public java.util.List<Integer> call() {
                    java.util.ArrayList<Integer> copy = new java.util.ArrayList<>(values.size());
                    for (Integer v : values) {
                        copy.add(v + baseValue);
                    }
                    return copy;
                }
            });
        }
    }

    @Benchmark
    public void andThen(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Single<java.util.List<Integer>> result = state.completable.andThen(state.next);
        blackhole.consume(result);
        java.util.List<Integer> value = result.blockingGet();
        blackhole.consume(value);
        for (Integer v : value) {
            blackhole.consume(v);
        }
    }
}