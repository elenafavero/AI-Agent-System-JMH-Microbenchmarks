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
public class FlowableConcatmapcompletabledelayerror_WithFunctionBooleanInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"8", "128"})
        public int prefetch;

        @Param({"true", "false"})
        public boolean tillTheEnd;

        @Param({"32", "256"})
        public int completableWork;

        public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public int[] workData;
        public volatile int sink;

        @Setup(Level.Trial)
        public void setup() {
            workData = new int[completableWork];
            for (int i = 0; i < completableWork; i++) {
                workData[i] = (i * 31) ^ (completableWork - i);
            }

            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount)
                .map(new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                    @Override
                    public java.lang.Integer apply(java.lang.Integer v) {
                        return java.lang.Integer.valueOf(v.intValue());
                    }
                });

            mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource>() {
                @Override
                public io.reactivex.rxjava3.core.CompletableSource apply(final java.lang.Integer value) {
                    return io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                        @Override
                        public void run() {
                            int base = value.intValue();
                            int acc = sink;
                            int[] localWorkData = workData;
                            for (int i = 0; i < localWorkData.length; i++) {
                                acc = (acc * 31) + (base ^ localWorkData[i]);
                            }
                            sink = acc;
                        }
                    });
                }
            };
        }
    }

    @Benchmark
    public void concatMapCompletableDelayError(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source = state.source;
        io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper = state.mapper;
        boolean tillTheEnd = state.tillTheEnd;
        int prefetch = state.prefetch;

        io.reactivex.rxjava3.core.Completable completable = source.concatMapCompletableDelayError(mapper, tillTheEnd, prefetch);

        blackhole.consume(source);
        blackhole.consume(mapper);
        blackhole.consume(tillTheEnd);
        blackhole.consume(prefetch);
        blackhole.consume(state.workData);
        blackhole.consume(completable);

        completable.blockingAwait();

        blackhole.consume(state.sink);
    }
}