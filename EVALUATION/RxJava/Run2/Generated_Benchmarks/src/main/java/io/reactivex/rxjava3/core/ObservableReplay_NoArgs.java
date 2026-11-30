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
public class ObservableReplay_NoArgs {

    @Param({"10", "1000"})
    public int itemCount;

    public io.reactivex.rxjava3.core.Observable<Integer> source;
    public java.util.List<Integer> items;

    @Setup
    public void setup() {
        items = new java.util.ArrayList<>(itemCount);
        for (int i = 0; i < itemCount; i++) {
            items.add(i);
        }
        source = io.reactivex.rxjava3.core.Observable.fromIterable(items);
    }

    @Benchmark
    public void replay(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.observables.ConnectableObservable<Integer> replayed = source.replay();
        blackhole.consume(replayed);

        io.reactivex.rxjava3.observers.DisposableObserver<Integer> observer = new io.reactivex.rxjava3.observers.DisposableObserver<Integer>() {
            @Override
            public void onNext(Integer t) {
                blackhole.consume(t);
            }

            @Override
            public void onError(Throwable e) {
                throw new RuntimeException(e);
            }

            @Override
            public void onComplete() {
                blackhole.consume(this);
            }
        };
        blackhole.consume(observer);

        replayed.subscribe(observer);
        io.reactivex.rxjava3.disposables.Disposable connection = replayed.connect();
        blackhole.consume(connection);
        blackhole.consume(observer.isDisposed());
        connection.dispose();
        blackhole.consume(connection.isDisposed());
    }
}