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
@State(Scope.Thread)
public class ParallelFlowableConcatmap_WithFunctionInt {

    @Param({"10", "1000"})
    public int itemCount;

    @Param({"8", "32"})
    public int prefetch;

    @Param({"2", "8"})
    public int innerCount;

    public int rails;

    public io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<java.lang.Integer>> mapper;

    @Setup(Level.Trial)
    public void setup() {
        rails = Math.max(2, java.lang.Runtime.getRuntime().availableProcessors());
        mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, org.reactivestreams.Publisher<java.lang.Integer>>() {
            @Override
            public org.reactivestreams.Publisher<java.lang.Integer> apply(java.lang.Integer v) {
                return io.reactivex.rxjava3.core.Flowable.range(v, innerCount);
            }
        };
    }

    @Benchmark
    public void concatMap(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> source =
                io.reactivex.rxjava3.core.Flowable.range(1, itemCount).parallel(rails);
        blackhole.consume(source);

        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> mapped = source.concatMap(mapper, prefetch);
        blackhole.consume(mapped);

        java.util.List<java.lang.Integer> result = mapped.sequential().toList().blockingGet();
        blackhole.consume(result);
    }
}