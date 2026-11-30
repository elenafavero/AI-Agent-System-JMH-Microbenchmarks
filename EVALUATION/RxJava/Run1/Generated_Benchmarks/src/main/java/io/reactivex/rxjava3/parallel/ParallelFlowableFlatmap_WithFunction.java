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
public class ParallelFlowableFlatmap_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"2", "8"})
        public int innerCount;

        public int parallelism;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>> mapper;
        public io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallelFlowable;

        @Setup(Level.Trial)
        public void setup() {
            parallelism = java.lang.Math.max(2, java.lang.Runtime.getRuntime().availableProcessors());
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>>() {
                @Override
                public org.reactivestreams.Publisher<? extends java.lang.Integer> apply(java.lang.Integer value) {
                    return io.reactivex.rxjava3.core.Flowable.range(value, innerCount).map(new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                        @Override
                        public java.lang.Integer apply(java.lang.Integer v) {
                            return v + 1;
                        }
                    });
                }
            };
            parallelFlowable = io.reactivex.rxjava3.core.Flowable.range(1, itemCount).parallel(parallelism);
        }
    }

    @Benchmark
    public void flatMap(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> mapped = state.parallelFlowable.flatMap(state.mapper);
        blackhole.consume(mapped);
        java.util.List<java.lang.Integer> result = mapped.sequential().toList().blockingGet();
        blackhole.consume(result);
        for (java.lang.Integer v : result) {
            blackhole.consume(v);
        }
    }
}