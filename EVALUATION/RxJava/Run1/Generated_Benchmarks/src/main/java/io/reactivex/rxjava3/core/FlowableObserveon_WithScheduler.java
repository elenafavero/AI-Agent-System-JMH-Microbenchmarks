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
@State(Scope.Thread)
public class FlowableObserveon_WithScheduler {

    @Param({"128", "1024"})
    public int itemCount;

    public int startValue;

    public io.reactivex.rxjava3.core.Scheduler scheduler;
    public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;

    @Setup(Level.Trial)
    public void setup() {
        startValue = 1;
        scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        source = io.reactivex.rxjava3.core.Flowable.range(startValue, itemCount);
    }

    @Benchmark
    public void observeOn(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable = source.observeOn(scheduler);
        blackhole.consume(flowable);
        java.util.List<java.lang.Integer> result = flowable.toList().blockingGet();
        blackhole.consume(result);
        for (java.lang.Integer value : result) {
            blackhole.consume(value);
        }
    }
}