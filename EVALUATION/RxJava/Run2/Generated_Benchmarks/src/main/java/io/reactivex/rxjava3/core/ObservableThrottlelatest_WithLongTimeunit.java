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
public class ObservableThrottlelatest_WithLongTimeunit {

    @Param({"128", "1024"})
    public int itemCount;

    @Param({"1", "10"})
    public long timeout;

    public java.util.concurrent.TimeUnit unit;
    public java.lang.Integer[] items;
    public io.reactivex.rxjava3.core.Scheduler scheduler;
    public boolean emitLast;
    public io.reactivex.rxjava3.subjects.PublishSubject<java.lang.Integer> subject;
    public io.reactivex.rxjava3.observers.DisposableObserver<java.lang.Integer> observer;
    public io.reactivex.rxjava3.disposables.Disposable subscription;
    public java.util.concurrent.CountDownLatch done;
    public java.lang.Integer completionValue;
    public java.lang.Throwable error;
    public int index;

    @Setup(Level.Trial)
    public void setup() {
        unit = java.util.concurrent.TimeUnit.MILLISECONDS;
        emitLast = false;
        scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
        items = new java.lang.Integer[itemCount];
        for (int i = 0; i < itemCount; i++) {
            items[i] = i;
        }
        completionValue = java.lang.Integer.valueOf(-1);
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        subject = io.reactivex.rxjava3.subjects.PublishSubject.create();
        done = new java.util.concurrent.CountDownLatch(1);
        error = null;
        index = 0;

        observer = new io.reactivex.rxjava3.observers.DisposableObserver<java.lang.Integer>() {
            @Override
            public void onNext(java.lang.Integer value) {
                index += value.intValue();
            }

            @Override
            public void onError(java.lang.Throwable e) {
                error = e;
                done.countDown();
            }

            @Override
            public void onComplete() {
                done.countDown();
            }
        };

        io.reactivex.rxjava3.core.Observable<java.lang.Integer> throttled =
                subject.throttleLatest(timeout, unit, scheduler, emitLast);

        subscription = throttled.subscribeWith(observer);
    }

    @Benchmark
    public void throttleLatest(org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.InterruptedException {
        blackhole.consume(subject);
        blackhole.consume(observer);
        blackhole.consume(subscription);
        blackhole.consume(done);

        for (int i = 0; i < itemCount; i++) {
            java.lang.Integer value = items[i];
            blackhole.consume(value);
            subject.onNext(value);
        }

        subject.onComplete();
        done.await();

        if (error != null) {
            throw new java.lang.RuntimeException(error);
        }

        blackhole.consume(index);
        blackhole.consume(completionValue);
    }
}