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

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
@State(Scope.Thread)
public class CompletableDelay_WithLongTimeunit {
    @Param({"10", "1000"})
    public int chainLength;

    public java.util.concurrent.TimeUnit unit;
    public long time;
    public io.reactivex.rxjava3.core.Completable source;
    public io.reactivex.rxjava3.schedulers.TestScheduler scheduler;

    @Setup(Level.Iteration)
    public void setup() {
        this.unit = java.util.concurrent.TimeUnit.MILLISECONDS;
        this.time = 1L;
        this.scheduler = new io.reactivex.rxjava3.schedulers.TestScheduler();

        io.reactivex.rxjava3.core.Completable c = io.reactivex.rxjava3.core.Completable.complete();
        for (int i = 0; i < chainLength; i++) {
            c = c.delay(time, unit, scheduler, false);
        }
        this.source = c;
    }

    @Benchmark
    public void delay(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.observers.TestObserver<Void> observer = source.test();
        blackhole.consume(observer);
        scheduler.advanceTimeBy(time * chainLength, unit);
        blackhole.consume(scheduler);
        observer.assertComplete();
        blackhole.consume(observer.isDisposed());
        blackhole.consume(chainLength);
        blackhole.consume(time);
        blackhole.consume(unit);
    }
}