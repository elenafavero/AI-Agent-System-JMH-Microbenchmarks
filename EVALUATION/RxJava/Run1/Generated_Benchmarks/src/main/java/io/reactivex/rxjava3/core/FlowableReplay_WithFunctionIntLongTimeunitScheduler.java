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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@org.openjdk.jmh.annotations.Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class FlowableReplay_WithFunctionIntLongTimeunitScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"128", "1024"})
        public int itemCount;

        @Param({"16", "64"})
        public int bufferSize;

        @Param({"1", "10"})
        public long time;

        public int mapAddend;

        public java.util.concurrent.TimeUnit unit;

        public io.reactivex.rxjava3.core.Scheduler scheduler;

        public io.reactivex.rxjava3.functions.Function<? super io.reactivex.rxjava3.core.Flowable<java.lang.Integer>, ? extends org.reactivestreams.Publisher<java.lang.Integer>> selector;

        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;

        @Setup
        public void setup() {
            this.unit = java.util.concurrent.TimeUnit.MILLISECONDS;
            this.scheduler = io.reactivex.rxjava3.schedulers.Schedulers.trampoline();
            this.mapAddend = 1;
            this.selector = new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.core.Flowable<java.lang.Integer>, org.reactivestreams.Publisher<java.lang.Integer>>() {
                @Override
                public org.reactivestreams.Publisher<java.lang.Integer> apply(io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable) {
                    return flowable
                        .map(new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                            @Override
                            public java.lang.Integer apply(java.lang.Integer value) {
                                return java.lang.Integer.valueOf(value.intValue() + mapAddend);
                            }
                        })
                        .take(itemCount);
                }
            };
            this.source = io.reactivex.rxjava3.core.Flowable.range(this.mapAddend, this.itemCount);
        }
    }

    @Benchmark
    public void replay(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable =
            state.source.replay(state.selector, state.bufferSize, state.time, state.unit, state.scheduler);

        blackhole.consume(flowable);

        flowable.blockingForEach(new io.reactivex.rxjava3.functions.Consumer<java.lang.Integer>() {
            @Override
            public void accept(java.lang.Integer value) {
                blackhole.consume(value);
            }
        });
    }
}