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
public class FlowableParallel_WithInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"2", "4"})
        public int parallelism;

        @Param({"16", "64"})
        public int work;

        public int start;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.core.Scheduler scheduler;

        @Setup
        public void setup() {
            start = 1;
            source = io.reactivex.rxjava3.core.Flowable.range(start, itemCount);
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
        }
    }

    @Benchmark
    public void parallel(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallelFlowable =
                state.source.parallel(state.parallelism);

        blackhole.consume(parallelFlowable);

        parallelFlowable
                .runOn(state.scheduler)
                .map(v -> {
                    int acc = v.intValue();
                    for (int i = 0; i < state.work; i++) {
                        acc = acc * 31 + i;
                        acc ^= acc >>> 16;
                    }
                    blackhole.consume(acc);
                    return java.lang.Integer.valueOf(acc);
                })
                .sequential()
                .blockingSubscribe(blackhole::consume);
    }
}