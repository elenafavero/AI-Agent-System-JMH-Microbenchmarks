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
public class CompletableMerge_WithIterable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int itemCount;

        public java.util.List<io.reactivex.rxjava3.core.CompletableSource> sources;
        public int work;

        @Setup(Level.Trial)
        public void setup() {
            work = 1024;
            sources = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                final int value = i;
                final int localWork = work;
                sources.add(io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                    @Override
                    public void run() {
                        int x = value;
                        for (int j = 0; j < localWork; j++) {
                            x = x * 31 + j;
                        }
                        if (x == java.lang.Integer.MIN_VALUE) {
                            throw new IllegalStateException();
                        }
                    }
                }));
            }
        }
    }

    @Benchmark
    public void mergeIterable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.merge(state.sources);
        blackhole.consume(completable);
        completable.blockingSubscribe();
        blackhole.consume(state.sources);
        blackhole.consume(state.work);
    }
}