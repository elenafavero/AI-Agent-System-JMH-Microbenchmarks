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
public class CompletableConcat_WithPublisher {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public java.util.List<io.reactivex.rxjava3.core.Completable> completables;
        public org.reactivestreams.Publisher<io.reactivex.rxjava3.core.Completable> publisher;

        @Setup(Level.Trial)
        public void setup() {
            completables = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                completables.add(io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                    @Override
                    public void run() throws java.lang.Throwable {
                    }
                }));
            }
            publisher = io.reactivex.rxjava3.core.Flowable.fromIterable(completables);
        }
    }

    @Benchmark
    public void concat(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        org.reactivestreams.Publisher<io.reactivex.rxjava3.core.Completable> localPublisher = state.publisher;
        blackhole.consume(localPublisher);
        io.reactivex.rxjava3.core.Completable result = io.reactivex.rxjava3.core.Completable.concat(localPublisher);
        blackhole.consume(result);
        result.blockingAwait();
        blackhole.consume(state.completables);
    }
}