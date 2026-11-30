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
public class FlowableConcatmapcompletable_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        public int completableSpan;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, ? extends io.reactivex.rxjava3.core.CompletableSource> mapper;

        @Setup(Level.Trial)
        public void setup() {
            completableSpan = 8;
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource>() {
                @Override
                public io.reactivex.rxjava3.core.CompletableSource apply(java.lang.Integer value) {
                    return io.reactivex.rxjava3.core.Flowable.range(value, completableSpan).ignoreElements();
                }
            };
        }
    }

    @Benchmark
    public void concatMapCompletable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source = state.source;
        io.reactivex.rxjava3.functions.Function<java.lang.Integer, ? extends io.reactivex.rxjava3.core.CompletableSource> mapper = state.mapper;
        io.reactivex.rxjava3.core.Completable result = source.concatMapCompletable(mapper);
        blackhole.consume(source);
        blackhole.consume(mapper);
        blackhole.consume(result);
        result.blockingAwait();
    }
}