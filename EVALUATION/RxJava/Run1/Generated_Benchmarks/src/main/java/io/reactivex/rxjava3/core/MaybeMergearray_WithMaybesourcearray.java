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
public class MaybeMergearray_WithMaybesourcearray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.core.MaybeSource<Integer>[] sources;
        public java.util.List<Integer> results;

        @Setup(Level.Trial)
        public void setup() {
            sources = new io.reactivex.rxjava3.core.MaybeSource[itemCount];
            for (int i = 0; i < itemCount; i++) {
                sources[i] = io.reactivex.rxjava3.core.Maybe.just(i);
            }
            results = new java.util.ArrayList<Integer>(itemCount);
        }
    }

    @Benchmark
    public void mergeArray(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.results.clear();
        io.reactivex.rxjava3.core.Flowable<Integer> flowable = io.reactivex.rxjava3.core.Maybe.mergeArray(state.sources);
        blackhole.consume(flowable);
        java.util.List<Integer> result = flowable.toList().blockingGet();
        blackhole.consume(result);
        for (Integer value : result) {
            blackhole.consume(value);
        }
        state.results.addAll(result);
        blackhole.consume(state.results);
    }
}