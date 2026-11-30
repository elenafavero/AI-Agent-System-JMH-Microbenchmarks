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
public class ObservablePublish_NoArgs {

    @Param({"10", "1000"})
    public int itemCount;

    public java.util.List<java.lang.Integer> values;
    public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;

    @Setup(Level.Trial)
    public void setup() {
        values = new java.util.ArrayList<>(itemCount);
        for (int i = 0; i < itemCount; i++) {
            values.add(i);
        }
        source = io.reactivex.rxjava3.core.Observable.fromIterable(values);
    }

    @Benchmark
    public void publish(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.observables.ConnectableObservable<java.lang.Integer> connectable = source.publish();
        blackhole.consume(connectable);

        io.reactivex.rxjava3.disposables.Disposable subscriber = connectable.subscribe(
            item -> blackhole.consume(item),
            error -> blackhole.consume(error),
            () -> blackhole.consume(connectable)
        );
        blackhole.consume(subscriber);

        io.reactivex.rxjava3.disposables.Disposable connection = connectable.connect();
        blackhole.consume(connection);

        connection.dispose();
        subscriber.dispose();
    }
}