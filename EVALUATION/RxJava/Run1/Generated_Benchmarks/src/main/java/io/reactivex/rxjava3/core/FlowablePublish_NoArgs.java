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
public class FlowablePublish_NoArgs {

    @Param({"10", "1000"})
    public int itemCount;

    public java.util.List<java.lang.Integer> values;
    public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;

    @Setup(Level.Trial)
    public void setup() {
        values = new java.util.ArrayList<>(itemCount);
        for (int i = 0; i < itemCount; i++) {
            values.add(i);
        }
        source = io.reactivex.rxjava3.core.Flowable.fromIterable(values);
    }

    @Benchmark
    public void publish(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.flowables.ConnectableFlowable<java.lang.Integer> connectable = source.publish();
        blackhole.consume(connectable);

        io.reactivex.rxjava3.subscribers.DisposableSubscriber<java.lang.Integer> subscriber =
            new io.reactivex.rxjava3.subscribers.DisposableSubscriber<java.lang.Integer>() {
                @Override
                public void onNext(java.lang.Integer t) {
                    blackhole.consume(t);
                }

                @Override
                public void onError(java.lang.Throwable t) {
                    blackhole.consume(t);
                }

                @Override
                public void onComplete() {
                    blackhole.consume(this);
                }
            };
        blackhole.consume(subscriber);

        connectable.subscribe(subscriber);
        io.reactivex.rxjava3.disposables.Disposable connection = connectable.connect();
        blackhole.consume(connection);
    }
}