package io.reactivex.rxjava3.parallel;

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
public class ParallelFlowableReduce_WithBifunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"2", "4"})
        public int parallelism;

        public io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer> reducer;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            reducer = new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer a, java.lang.Integer b) {
                    return java.lang.Integer.valueOf(a.intValue() + b.intValue());
                }
            };
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
        }
    }

    @Benchmark
    public void reduce(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source = state.source;
        blackhole.consume(source);

        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallelFlowable = source.parallel(state.parallelism);
        blackhole.consume(parallelFlowable);

        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> reduced = parallelFlowable.reduce(state.reducer);
        blackhole.consume(reduced);

        java.util.List<java.lang.Integer> result = reduced.toList().blockingGet();
        blackhole.consume(result);
    }

    @Benchmark
    public void baseline_parallelToList(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source = state.source;
        blackhole.consume(source);

        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallelFlowable = source.parallel(state.parallelism);
        blackhole.consume(parallelFlowable);

        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> sequential = parallelFlowable.sequential();
        blackhole.consume(sequential);

        java.util.List<java.lang.Integer> result = sequential.toList().blockingGet();
        blackhole.consume(result);
    }
}