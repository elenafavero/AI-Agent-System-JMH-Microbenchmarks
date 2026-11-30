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
public class FlowableTimeout_WithLongTimeunit {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"1", "5"})
        public long timeout;

        public java.util.concurrent.TimeUnit unit;
        public java.util.List<Integer> items;
        public io.reactivex.rxjava3.core.Flowable<Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            unit = java.util.concurrent.TimeUnit.DAYS;
            items = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                items.add(i);
            }
            source = io.reactivex.rxjava3.core.Flowable.fromIterable(items);
        }
    }

    @Benchmark
    public void timeout(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<Integer> flowable = state.source.timeout(state.timeout, state.unit);
        blackhole.consume(flowable);
        java.util.List<Integer> result = flowable.toList().blockingGet();
        blackhole.consume(result);
        for (Integer v : result) {
            blackhole.consume(v);
        }
    }
}