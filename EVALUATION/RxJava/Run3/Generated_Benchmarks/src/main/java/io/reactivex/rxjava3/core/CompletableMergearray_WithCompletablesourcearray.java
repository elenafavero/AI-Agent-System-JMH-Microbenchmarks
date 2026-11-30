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
public class CompletableMergearray_WithCompletablesourcearray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int sourceCount;

        public io.reactivex.rxjava3.core.CompletableSource[] sources;
        public int value;

        @Setup(Level.Trial)
        public void setup() {
            value = 1;
            sources = new io.reactivex.rxjava3.core.CompletableSource[sourceCount];
            for (int i = 0; i < sourceCount; i++) {
                sources[i] = io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                    @Override
                    public void run() {
                        int x = value;
                        if (x == Integer.MIN_VALUE) {
                            throw new IllegalStateException();
                        }
                    }
                });
            }
        }
    }

    @Benchmark
    public void mergeArray(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.mergeArray(state.sources);
        blackhole.consume(completable);
        io.reactivex.rxjava3.disposables.Disposable disposable = completable.subscribe();
        blackhole.consume(disposable);
    }
}