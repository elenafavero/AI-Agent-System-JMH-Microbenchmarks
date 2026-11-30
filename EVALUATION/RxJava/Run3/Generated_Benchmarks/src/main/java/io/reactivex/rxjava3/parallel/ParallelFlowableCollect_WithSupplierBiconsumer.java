package io.reactivex.rxjava3.parallel;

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
public class ParallelFlowableCollect_WithSupplierBiconsumer {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"2", "4"})
        public int parallelism;

        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallelSource;
        public io.reactivex.rxjava3.functions.Supplier<java.util.ArrayList<java.lang.Integer>> collectionSupplier;
        public io.reactivex.rxjava3.functions.BiConsumer<java.util.ArrayList<java.lang.Integer>, java.lang.Integer> collector;

        @Setup
        public void setup() {
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            parallelSource = source.parallel(parallelism);
            collectionSupplier = new io.reactivex.rxjava3.functions.Supplier<java.util.ArrayList<java.lang.Integer>>() {
                @Override
                public java.util.ArrayList<java.lang.Integer> get() {
                    return new java.util.ArrayList<java.lang.Integer>();
                }
            };
            collector = new io.reactivex.rxjava3.functions.BiConsumer<java.util.ArrayList<java.lang.Integer>, java.lang.Integer>() {
                @Override
                public void accept(java.util.ArrayList<java.lang.Integer> list, java.lang.Integer value) {
                    list.add(value);
                }
            };
        }
    }

    @Benchmark
    public void collect(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.util.ArrayList<java.lang.Integer>> collected =
                state.parallelSource.collect(state.collectionSupplier, state.collector);
        blackhole.consume(collected);

        java.util.List<java.util.ArrayList<java.lang.Integer>> result =
                collected.sequential().toList().blockingGet();
        blackhole.consume(result);

        int totalSize = 0;
        int totalSum = 0;
        for (java.util.ArrayList<java.lang.Integer> list : result) {
            blackhole.consume(list);
            totalSize += list.size();
            for (java.lang.Integer value : list) {
                totalSum += value.intValue();
                blackhole.consume(value);
            }
        }
        blackhole.consume(totalSize);
        blackhole.consume(totalSum);
    }
}