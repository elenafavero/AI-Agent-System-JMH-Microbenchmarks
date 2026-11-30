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
public class SingleContains_WithObject {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int targetValue;
        public java.util.List<io.reactivex.rxjava3.core.Single<java.lang.Integer>> sources;
        public java.util.List<java.lang.Integer> values;

        @Setup
        public void setup() {
            values = new java.util.ArrayList<>(itemCount);
            sources = new java.util.ArrayList<>(itemCount);

            for (int i = 0; i < itemCount; i++) {
                java.lang.Integer value = java.lang.Integer.valueOf(i);
                values.add(value);
                sources.add(io.reactivex.rxjava3.core.Single.just(value));
            }

            targetValue = itemCount - 1;
        }
    }

    @Benchmark
    public void contains(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.List<io.reactivex.rxjava3.core.Single<java.lang.Integer>> localSources = state.sources;
        java.util.List<java.lang.Integer> localValues = state.values;
        int localItemCount = state.itemCount;
        int localTargetValue = state.targetValue;

        for (int i = 0; i < localItemCount; i++) {
            io.reactivex.rxjava3.core.Single<java.lang.Integer> source = localSources.get(i);
            java.lang.Integer item = localValues.get((i + localTargetValue) % localItemCount);
            blackhole.consume(source);
            blackhole.consume(item);

            io.reactivex.rxjava3.core.Single<java.lang.Boolean> result = source.contains(item);
            blackhole.consume(result);

            java.lang.Boolean value = result.blockingGet();
            blackhole.consume(value);
        }
    }
}