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
public class SingleConcat_WithIterable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public java.util.List<io.reactivex.rxjava3.core.SingleSource<? extends Integer>> sources;
        public Integer baseValue;

        @Setup
        public void setup() {
            baseValue = Integer.valueOf(itemCount);
            sources = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                sources.add(io.reactivex.rxjava3.core.Single.just(baseValue + i));
            }
        }
    }

    @Benchmark
    public void concatIterable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.List<io.reactivex.rxjava3.core.SingleSource<? extends Integer>> localSources = state.sources;
        blackhole.consume(localSources);
        io.reactivex.rxjava3.core.Flowable<Integer> flowable = io.reactivex.rxjava3.core.Single.concat(localSources);
        blackhole.consume(flowable);
        java.util.List<Integer> values = flowable.toList().blockingGet();
        blackhole.consume(values);
        for (Integer value : values) {
            blackhole.consume(value);
        }
    }
}