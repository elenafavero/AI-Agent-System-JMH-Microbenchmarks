package io.reactivex.rxjava3.parallel;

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
public class ParallelFlowableSequential_WithInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"2", "4"})
        public int parallelism;

        @Param({"8", "64"})
        public int prefetch;

        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public int expectedSum;

        @Setup
        public void setup() {
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            expectedSum = (itemCount * (itemCount + 1)) / 2;
        }
    }

    @Benchmark
    public void sequential(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallelFlowable =
                state.source.parallel(state.parallelism);
        blackhole.consume(parallelFlowable);

        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> sequential =
                parallelFlowable.sequential(state.prefetch);
        blackhole.consume(sequential);

        java.lang.Integer sum = sequential.reduce(0, new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
            @Override
            public java.lang.Integer apply(java.lang.Integer a, java.lang.Integer b) {
                return a + b;
            }
        }).blockingGet();

        blackhole.consume(sum);
        blackhole.consume(sum.intValue() == state.expectedSum);
    }
}