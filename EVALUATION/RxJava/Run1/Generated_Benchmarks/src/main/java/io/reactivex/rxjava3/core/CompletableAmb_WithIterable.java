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
public class CompletableAmb_WithIterable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int itemCount;

        @Param({"1024", "4096"})
        public int spinIterations;

        public java.util.List<io.reactivex.rxjava3.core.CompletableSource> sources;
        public int winnerIndex;

        @Setup(Level.Trial)
        public void setup() {
            winnerIndex = itemCount / 2;

            sources = new java.util.ArrayList<io.reactivex.rxjava3.core.CompletableSource>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                final int index = i;
                if (index == winnerIndex) {
                    sources.add(io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                        @Override
                        public void run() {
                            int acc = index + 1;
                            for (int j = 0; j < spinIterations; j++) {
                                acc = acc * 31 + j;
                            }
                            if (acc == Integer.MIN_VALUE) {
                                throw new IllegalStateException();
                            }
                        }
                    }));
                } else {
                    sources.add(io.reactivex.rxjava3.core.Completable.never());
                }
            }
        }
    }

    @Benchmark
    public void amb(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        java.util.List<io.reactivex.rxjava3.core.CompletableSource> localSources = state.sources;
        blackhole.consume(localSources);

        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.amb(localSources);
        blackhole.consume(completable);

        completable.blockingAwait();

        blackhole.consume(state.winnerIndex);
        blackhole.consume(state.itemCount);
        blackhole.consume(state.spinIterations);
    }
}