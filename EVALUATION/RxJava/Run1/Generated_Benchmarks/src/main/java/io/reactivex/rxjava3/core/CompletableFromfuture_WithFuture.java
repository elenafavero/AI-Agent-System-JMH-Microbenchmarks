package io.reactivex.rxjava3.core;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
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
public class CompletableFromfuture_WithFuture {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int seed;
        public int[] values;
        public Future<?> future;

        @Setup(Level.Trial)
        public void setup() {
            seed = itemCount;
            values = new int[itemCount];
            int value = seed;
            for (int i = 0; i < itemCount; i++) {
                value += (i ^ seed);
                values[i] = value;
            }
            future = java.util.concurrent.CompletableFuture.completedFuture(java.lang.Integer.valueOf(value));
        }
    }

    @Benchmark
    public void fromFuture(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int checksum = state.seed;
        int[] values = state.values;
        for (int i = 0; i < values.length; i++) {
            checksum ^= (values[i] + i);
        }
        blackhole.consume(checksum);

        Future<?> future = state.future;
        blackhole.consume(future);

        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.fromFuture(future);
        blackhole.consume(completable);

        completable.blockingAwait();
    }
}