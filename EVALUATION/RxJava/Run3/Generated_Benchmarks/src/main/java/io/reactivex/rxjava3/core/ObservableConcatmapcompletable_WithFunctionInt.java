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
public class ObservableConcatmapcompletable_WithFunctionInt {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"16", "256"})
        public int itemCount;

        @Param({"8", "64"})
        public int capacityHint;

        public int startValue;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper;

        @Setup(Level.Trial)
        public void setup() {
            startValue = 1;
            source = io.reactivex.rxjava3.core.Observable.range(startValue, itemCount);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource>() {
                @Override
                public io.reactivex.rxjava3.core.CompletableSource apply(final java.lang.Integer value) {
                    return io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                        @Override
                        public void run() {
                            java.lang.Integer computed = java.lang.Integer.valueOf(value.intValue() + startValue);
                            if (computed.intValue() == java.lang.Integer.MIN_VALUE) {
                                throw new java.lang.IllegalStateException(computed.toString());
                            }
                        }
                    });
                }
            };
        }
    }

    @Benchmark
    public void concatMapCompletable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> source = state.source;
        io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper = state.mapper;
        int capacityHint = state.capacityHint;
        blackhole.consume(source);
        blackhole.consume(mapper);
        blackhole.consume(capacityHint);
        io.reactivex.rxjava3.core.Completable completable = source.concatMapCompletable(mapper, capacityHint);
        blackhole.consume(completable);
        completable.blockingAwait();
    }
}