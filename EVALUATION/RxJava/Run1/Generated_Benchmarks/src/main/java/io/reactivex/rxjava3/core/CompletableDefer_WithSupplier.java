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
public class CompletableDefer_WithSupplier {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int[] values;
        public int mask;
        public io.reactivex.rxjava3.functions.Supplier<? extends io.reactivex.rxjava3.core.CompletableSource> supplier;
        public io.reactivex.rxjava3.core.Completable directCompletable;

        @Setup(Level.Iteration)
        public void setup() {
            values = new int[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }
            mask = itemCount * 31 + 7;

            supplier = new io.reactivex.rxjava3.functions.Supplier<io.reactivex.rxjava3.core.CompletableSource>() {
                @Override
                public io.reactivex.rxjava3.core.CompletableSource get() {
                    final int[] localValues = values;
                    final int localMask = mask;
                    return io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                        @Override
                        public void run() {
                            int index = localMask % localValues.length;
                            localValues[index] = (localValues[index] ^ localMask) + 1;
                        }
                    });
                }
            };

            directCompletable = io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    int[] localValues = values;
                    int localMask = mask;
                    int index = localMask % localValues.length;
                    localValues[index] = (localValues[index] ^ localMask) + 1;
                }
            });
        }
    }

    @Benchmark
    public void defer(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.defer(state.supplier);
        blackhole.consume(completable);
        completable.blockingAwait();
        int index = state.mask % state.values.length;
        blackhole.consume(state.values[index]);
    }

    @Benchmark
    public void direct(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Completable completable = state.directCompletable;
        blackhole.consume(completable);
        completable.blockingAwait();
        int index = state.mask % state.values.length;
        blackhole.consume(state.values[index]);
    }
}