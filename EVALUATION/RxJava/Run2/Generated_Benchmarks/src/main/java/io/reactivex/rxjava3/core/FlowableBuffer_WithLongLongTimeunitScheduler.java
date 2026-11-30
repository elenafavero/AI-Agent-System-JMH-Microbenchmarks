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
public class FlowableBuffer_WithLongLongTimeunitScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"1", "10"})
        public int timespanMillis;

        @Param({"2", "20"})
        public int timeskipMillis;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public java.util.concurrent.TimeUnit unit;
        public java.lang.Integer[] items;
        public int requestBatchSize;

        @Setup(Level.Trial)
        public void setup() {
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
            unit = java.util.concurrent.TimeUnit.MILLISECONDS;
            items = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                items[i] = i + 1;
            }
            requestBatchSize = itemCount;
            source = io.reactivex.rxjava3.core.Flowable.fromArray(items)
                    .hide()
                    .rebatchRequests(requestBatchSize);
        }
    }

    @Benchmark
    public void buffer(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        state.source
                .buffer(state.timespanMillis, state.timeskipMillis, state.unit, state.scheduler)
                .blockingForEach(blackhole::consume);
    }
}