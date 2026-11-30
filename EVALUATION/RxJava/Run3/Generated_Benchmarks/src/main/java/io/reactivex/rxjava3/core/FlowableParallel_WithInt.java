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
public class FlowableParallel_WithInt {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"1000", "100000"})
        public int itemCount;

        @Param({"2", "4"})
        public int parallelism;

        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;

        @Setup
        public void setup() {
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
        }
    }

    @Benchmark
    public void parallel(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallelFlowable = state.source.parallel(state.parallelism);
        blackhole.consume(parallelFlowable);

        java.lang.Integer result = parallelFlowable
            .runOn(io.reactivex.rxjava3.schedulers.Schedulers.computation())
            .map(new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer v) {
                    int x = v.intValue();
                    x = x * 31 + 17;
                    x ^= (x << 7);
                    x ^= (x >>> 3);
                    x = x * 13 + 7;
                    return java.lang.Integer.valueOf(x);
                }
            })
            .sequential()
            .reduce(new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer a, java.lang.Integer b) {
                    return java.lang.Integer.valueOf(a.intValue() ^ b.intValue());
                }
            })
            .blockingGet();

        blackhole.consume(result);
    }
}