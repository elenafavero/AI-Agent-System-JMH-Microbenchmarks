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
public class SingleObserveon_WithScheduler {
    @Param({"10", "1000"})
    public int value;

    public io.reactivex.rxjava3.core.Scheduler scheduler;
    public io.reactivex.rxjava3.core.Single<java.lang.Integer> source;

    @Setup
    public void setup() {
        scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
        source = io.reactivex.rxjava3.core.Single.just(value);
    }

    @Benchmark
    public void observeOn(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Single<java.lang.Integer> observed = source.observeOn(scheduler);
        blackhole.consume(source);
        blackhole.consume(scheduler);
        blackhole.consume(observed);
        java.lang.Integer result = observed.blockingGet();
        blackhole.consume(result);
    }
}