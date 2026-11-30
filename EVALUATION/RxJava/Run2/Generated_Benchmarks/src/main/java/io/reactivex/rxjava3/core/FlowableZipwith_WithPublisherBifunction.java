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
@State(Scope.Thread)
public class FlowableZipwith_WithPublisherBifunction {

    @Param({"10", "1000"})
    public int itemCount;

    public int startValue;
    public org.reactivestreams.Publisher<java.lang.Integer> other;
    public io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer> zipper;

    @Setup
    public void setup() {
        startValue = 1;
        other = io.reactivex.rxjava3.core.Flowable.range(startValue, itemCount);
        zipper = new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
            @Override
            public java.lang.Integer apply(java.lang.Integer a, java.lang.Integer b) {
                return a + b;
            }
        };
    }

    @Benchmark
    public void zipWithPublisherBiFunction(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source =
                io.reactivex.rxjava3.core.Flowable.range(startValue, itemCount);
        blackhole.consume(source);

        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> zipped = source.zipWith(other, zipper);
        blackhole.consume(zipped);

        java.util.List<java.lang.Integer> result = zipped.toList().blockingGet();
        blackhole.consume(result);

        for (java.lang.Integer value : result) {
            blackhole.consume(value);
        }
    }
}