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
public class FlowableSwitchmapcompletable_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"16", "64"})
        public int completableWork;

        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, ? extends io.reactivex.rxjava3.core.CompletableSource> mapper;
        public java.util.concurrent.atomic.AtomicInteger workSink;

        @Setup
        public void setup() {
            workSink = new java.util.concurrent.atomic.AtomicInteger();
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource>() {
                @Override
                public io.reactivex.rxjava3.core.CompletableSource apply(final java.lang.Integer value) {
                    return io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                        @Override
                        public void run() {
                            int sum = workSink.get();
                            int base = value.intValue();
                            for (int i = 0; i < completableWork; i++) {
                                sum = sum * 31 + base + i;
                            }
                            workSink.lazySet(sum);
                        }
                    });
                }
            };
        }
    }

    @Benchmark
    public void switchMapCompletable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Completable completable = state.source.switchMapCompletable(state.mapper);
        blackhole.consume(completable);
        completable.blockingAwait();
        blackhole.consume(state.workSink.get());
        blackhole.consume(state.source);
        blackhole.consume(state.mapper);
        blackhole.consume(state.itemCount);
        blackhole.consume(state.completableWork);
        blackhole.consume(state.workSink);
    }
}