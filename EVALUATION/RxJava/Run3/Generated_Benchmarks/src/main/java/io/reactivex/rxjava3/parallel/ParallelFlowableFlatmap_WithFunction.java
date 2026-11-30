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

        @Param({"2", "4"})
        public int innerCount;

        public int parallelism;

        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>> mapper;

        public java.util.List<java.lang.Integer> sourceData;

        @Setup(Level.Trial)
        public void setup() {
            parallelism = Math.max(2, java.lang.Runtime.getRuntime().availableProcessors());
            sourceData = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                sourceData.add(i);
            }
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<? extends java.lang.Integer>>() {
                @Override
                public org.reactivestreams.Publisher<? extends java.lang.Integer> apply(java.lang.Integer v) {
                    return io.reactivex.rxjava3.core.Flowable.range(v, innerCount).map(new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                        @Override
                        public java.lang.Integer apply(java.lang.Integer w) {
                            return w + 1;
                        }
                    });
                }
            };
        }
    }

    @Benchmark
    public void flatMap(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source =
            io.reactivex.rxjava3.core.Flowable.fromIterable(state.sourceData);
        blackhole.consume(source);

        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallel =
            source.parallel(state.parallelism);
        blackhole.consume(parallel);

        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> mapped =
            parallel.flatMap(state.mapper);
        blackhole.consume(mapped);

        java.util.List<java.lang.Integer> result =
            mapped.sequential().toList().blockingGet();
        blackhole.consume(result);
    }
}