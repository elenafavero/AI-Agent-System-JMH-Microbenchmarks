package io.reactivex.rxjava3.core;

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
public class CompletableMergearraydelayerror_WithCompletablesourcearray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int sourceCount;

        public io.reactivex.rxjava3.core.CompletableSource[] sources;

        @Setup
        public void setup() {
            sources = new io.reactivex.rxjava3.core.CompletableSource[sourceCount];
            for (int i = 0; i < sourceCount; i++) {
                sources[i] = io.reactivex.rxjava3.core.Completable.complete();
            }
        }
    }

    @Benchmark
    public void mergeArrayDelayError(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.mergeArrayDelayError(state.sources);
        blackhole.consume(completable);
        completable.blockingAwait();
        blackhole.consume(state.sources);
    }
}