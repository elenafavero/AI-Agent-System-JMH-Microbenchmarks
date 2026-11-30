package io.reactivex.rxjava3.observables;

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
public class ConnectableObservableAutoconnect_NoArgs {

    @Param({"10", "1000"})
    public int itemCount;

    public int start;

    @Setup
    public void setup() {
        start = 1;
    }

    @Benchmark
    public void autoConnect(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.observables.ConnectableObservable<java.lang.Integer> source =
                io.reactivex.rxjava3.core.Observable.range(start, itemCount).publish();
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> observable = source.autoConnect();

        blackhole.consume(source);
        blackhole.consume(observable);

        observable.blockingSubscribe(blackhole::consume);
    }
}