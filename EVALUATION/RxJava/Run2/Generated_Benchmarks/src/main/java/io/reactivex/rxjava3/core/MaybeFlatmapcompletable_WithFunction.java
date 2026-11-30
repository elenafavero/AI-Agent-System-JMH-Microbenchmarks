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
public class MaybeFlatmapcompletable_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int value;
        public int[] payload;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper;
        public io.reactivex.rxjava3.core.Completable assembled;

        @Setup(Level.Trial)
        public void setup() {
            value = itemCount;
            payload = new int[itemCount];
            for (int i = 0; i < itemCount; i++) {
                payload[i] = value + i;
            }

            source = io.reactivex.rxjava3.core.Maybe.just(value);

            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource>() {
                @Override
                public io.reactivex.rxjava3.core.CompletableSource apply(final java.lang.Integer v) {
                    return io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                        @Override
                        public void run() throws java.lang.Throwable {
                            int sum = 1;
                            int[] localPayload = payload;
                            for (int i = 0; i < localPayload.length; i++) {
                                sum = 31 * sum + (localPayload[i] ^ v.intValue());
                            }
                            MaybeFlatmapcompletable_WithFunctionHolder.WORK_SINK.lazySet(sum);
                        }
                    });
                }
            };

            assembled = source.flatMapCompletable(mapper);
        }
    }

    static final class MaybeFlatmapcompletable_WithFunctionHolder {
        static final java.util.concurrent.atomic.AtomicInteger WORK_SINK = new java.util.concurrent.atomic.AtomicInteger();
    }

    @Benchmark
    public void flatMapCompletable(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.disposables.Disposable disposable = state.assembled.subscribe();
        blackhole.consume(disposable);
        state.assembled.blockingAwait();
        blackhole.consume(MaybeFlatmapcompletable_WithFunctionHolder.WORK_SINK.get());
    }
}