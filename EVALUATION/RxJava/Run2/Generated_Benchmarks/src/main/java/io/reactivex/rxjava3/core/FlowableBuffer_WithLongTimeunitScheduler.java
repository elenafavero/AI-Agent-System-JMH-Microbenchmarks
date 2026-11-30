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
public class FlowableBuffer_WithLongTimeunitScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        @Param({"1", "10"})
        public long timespan;

        public java.util.concurrent.TimeUnit unit;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public java.util.List<Integer> items;
        public io.reactivex.rxjava3.core.Flowable<Integer> source;
        public int prefetch;

        @Setup(Level.Trial)
        public void setup() {
            unit = java.util.concurrent.TimeUnit.DAYS;
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
            items = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                items.add(i);
            }
            source = io.reactivex.rxjava3.core.Flowable.fromIterable(items);
            prefetch = itemCount;
        }
    }

    @Benchmark
    public void buffer(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Flowable<java.util.List<Integer>> buffered =
                state.source.buffer(state.timespan, state.unit, state.scheduler);

        blackhole.consume(buffered);

        java.lang.Iterable<java.util.List<Integer>> iterable = buffered.blockingIterable();
        blackhole.consume(iterable);

        for (java.util.List<Integer> list : iterable) {
            blackhole.consume(list);
            for (Integer value : list) {
                blackhole.consume(value);
            }
        }
    }
}