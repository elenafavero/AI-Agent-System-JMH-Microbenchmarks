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
public class CompletableObserveon_WithScheduler {

    @Param({"10", "1000"})
    public int work;

    public io.reactivex.rxjava3.core.Scheduler scheduler;
    public int[] values;

    @Setup
    public void setup() {
        scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
        values = new int[work];
        for (int i = 0; i < work; i++) {
            values[i] = (i * 31) + 17;
        }
    }

    @Benchmark
    public void observeOn(org.openjdk.jmh.infra.Blackhole blackhole) {
        final int[] localValues = values;
        io.reactivex.rxjava3.core.Completable source = io.reactivex.rxjava3.core.Completable.fromRunnable(new java.lang.Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < localValues.length; i++) {
                    blackhole.consume(localValues[i]);
                }
            }
        });
        io.reactivex.rxjava3.core.Completable observed = source.observeOn(scheduler);
        blackhole.consume(localValues);
        blackhole.consume(source);
        blackhole.consume(scheduler);
        blackhole.consume(observed);
        observed.blockingAwait();
    }

    @Benchmark
    public void baseline(org.openjdk.jmh.infra.Blackhole blackhole) {
        final int[] localValues = values;
        io.reactivex.rxjava3.core.Completable source = io.reactivex.rxjava3.core.Completable.fromRunnable(new java.lang.Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < localValues.length; i++) {
                    blackhole.consume(localValues[i]);
                }
            }
        });
        blackhole.consume(localValues);
        blackhole.consume(source);
        source.blockingAwait();
    }
}