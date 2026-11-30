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
public class SingleConcat_WithSinglesourceSinglesource {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int baseValue;

        public int firstValue;
        public int secondValue;
        public io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer> source1;
        public io.reactivex.rxjava3.core.SingleSource<? extends java.lang.Integer> source2;

        @Setup(Level.Iteration)
        public void setup() {
            firstValue = baseValue;
            secondValue = baseValue + 1;
            source1 = io.reactivex.rxjava3.core.Single.fromCallable(new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    return firstValue;
                }
            });
            source2 = io.reactivex.rxjava3.core.Single.fromCallable(new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    return secondValue;
                }
            });
        }
    }

    @Benchmark
    public void concat(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable =
                io.reactivex.rxjava3.core.Single.concat(state.source1, state.source2);
        blackhole.consume(flowable);

        java.lang.Integer[] result = flowable.toList().blockingGet().toArray(new java.lang.Integer[0]);
        blackhole.consume(result);
        blackhole.consume(result[0]);
        blackhole.consume(result[1]);
    }
}