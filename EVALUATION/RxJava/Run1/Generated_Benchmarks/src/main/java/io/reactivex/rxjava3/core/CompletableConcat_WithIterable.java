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
public class CompletableConcat_WithIterable {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100", "1000"})
        public int itemCount;

        public java.util.List<io.reactivex.rxjava3.core.CompletableSource> sources;
        public int repeatCount;

        @Setup(Level.Trial)
        public void setup() {
            repeatCount = itemCount;
            sources = new java.util.ArrayList<io.reactivex.rxjava3.core.CompletableSource>(repeatCount);
            for (int i = 0; i < repeatCount; i++) {
                sources.add(io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                    @Override
                    public void run() {
                    }
                }));
            }
        }
    }

    @Benchmark
    public void concat(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.List<io.reactivex.rxjava3.core.CompletableSource> localSources = state.sources;
        blackhole.consume(localSources);
        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.concat(localSources);
        blackhole.consume(completable);
        completable.blockingAwait();
        blackhole.consume(completable);
    }
}