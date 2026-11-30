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
public class CompletableAndthen_WithCompletablesource {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int value;
        public io.reactivex.rxjava3.core.Completable source;
        public io.reactivex.rxjava3.core.CompletableSource next;

        @Setup(Level.Trial)
        public void setup() {
            value = itemCount;
            source = io.reactivex.rxjava3.core.Observable.range(1, value).ignoreElements();
            next = io.reactivex.rxjava3.core.Observable.range(value + 1, value).ignoreElements();
        }
    }

    @Benchmark
    public void andThen(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Completable result = state.source.andThen(state.next);
        blackhole.consume(state.source);
        blackhole.consume(state.next);
        blackhole.consume(result);
        result.blockingAwait();
    }
}