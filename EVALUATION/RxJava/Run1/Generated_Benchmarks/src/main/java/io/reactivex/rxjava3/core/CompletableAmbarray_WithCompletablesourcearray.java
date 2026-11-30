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
public class CompletableAmbarray_WithCompletablesourcearray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.core.CompletableSource[] sources;
        public int winnerIndex;

        @Setup(Level.Trial)
        public void setup() {
            winnerIndex = itemCount / 2;
            sources = new io.reactivex.rxjava3.core.CompletableSource[itemCount];
            for (int i = 0; i < itemCount; i++) {
                if (i == winnerIndex) {
                    sources[i] = io.reactivex.rxjava3.core.Completable.complete();
                } else {
                    sources[i] = io.reactivex.rxjava3.core.Completable.never();
                }
            }
        }
    }

    @Benchmark
    public void ambArray(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.CompletableSource[] localSources = state.sources;
        blackhole.consume(localSources);

        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.ambArray(localSources);
        blackhole.consume(completable);

        io.reactivex.rxjava3.disposables.Disposable disposable = completable.subscribe();
        blackhole.consume(disposable);

        completable.blockingAwait();

        blackhole.consume(disposable.isDisposed());
        blackhole.consume(state.winnerIndex);
    }
}