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
import org.openjdk.jmh.infra.Blackhole;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
@State(Scope.Thread)
public class FlowableParallel_NoArgs {

    @Param({"10", "1000"})
    public int itemCount;

    public int value;

    public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;

    @Setup
    public void setup() {
        value = 777;
        source = io.reactivex.rxjava3.core.Flowable.range(value, itemCount);
    }

    @Benchmark
    public void parallel(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> localSource = source;
        blackhole.consume(localSource);

        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallelFlowable = localSource.parallel();
        blackhole.consume(parallelFlowable);

        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> mapped =
                parallelFlowable.map(new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                    @Override
                    public java.lang.Integer apply(java.lang.Integer t) {
                        return t + value;
                    }
                });
        blackhole.consume(mapped);

        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> executed = mapped.sequential();
        blackhole.consume(executed);

        executed.blockingSubscribe(new io.reactivex.rxjava3.functions.Consumer<java.lang.Integer>() {
            @Override
            public void accept(java.lang.Integer t) {
                blackhole.consume(t);
            }
        });
    }
}