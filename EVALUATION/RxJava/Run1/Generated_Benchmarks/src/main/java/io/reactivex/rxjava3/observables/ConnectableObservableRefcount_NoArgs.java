package io.reactivex.rxjava3.observables;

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
public class ConnectableObservableRefcount_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int start;

        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public io.reactivex.rxjava3.observables.ConnectableObservable<java.lang.Integer> connectable;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> refCounted;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> autoConnected;

        @Setup(Level.Iteration)
        public void setup() {
            start = 1;
            source = io.reactivex.rxjava3.core.Observable.range(start, itemCount);
            connectable = source.publish();
            refCounted = connectable.refCount();
            autoConnected = source.publish().autoConnect();
        }
    }

    @Benchmark
    public void refCount(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.source);
        blackhole.consume(state.connectable);
        blackhole.consume(state.refCounted);
        state.refCounted.blockingSubscribe(blackhole::consume);
    }

    @Benchmark
    public void baseline(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.source);
        state.source.blockingSubscribe(blackhole::consume);
    }

    @Benchmark
    public void autoConnect(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.source);
        blackhole.consume(state.autoConnected);
        state.autoConnected.blockingSubscribe(blackhole::consume);
    }
}