package io.reactivex.rxjava3.parallel;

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
public class ParallelFlowableFrom_WithPublisherInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"2", "4"})
        public int parallelism;

        public java.util.List<java.lang.Integer> items;
        public org.reactivestreams.Publisher<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Consumer<java.lang.Integer> consumer;
        public io.reactivex.rxjava3.functions.Supplier<java.lang.Integer> initialSupplier;
        public io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer> railReducer;
        public io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer> finalReducer;

        @Setup(Level.Trial)
        public void setup() {
            items = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                items.add(java.lang.Integer.valueOf(i));
            }
            source = io.reactivex.rxjava3.core.Flowable.fromIterable(items);
            consumer = new io.reactivex.rxjava3.functions.Consumer<java.lang.Integer>() {
                @Override
                public void accept(java.lang.Integer value) {
                }
            };
            initialSupplier = new io.reactivex.rxjava3.functions.Supplier<java.lang.Integer>() {
                @Override
                public java.lang.Integer get() {
                    return java.lang.Integer.valueOf(0);
                }
            };
            railReducer = new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer sum, java.lang.Integer value) {
                    return java.lang.Integer.valueOf(sum.intValue() + value.intValue());
                }
            };
            finalReducer = new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer left, java.lang.Integer right) {
                    return java.lang.Integer.valueOf(left.intValue() + right.intValue());
                }
            };
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallel =
                io.reactivex.rxjava3.parallel.ParallelFlowable.from(state.source, state.parallelism);
        blackhole.consume(parallel);

        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> reducedParallel =
                parallel.reduce(state.initialSupplier, state.railReducer);
        blackhole.consume(reducedParallel);

        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> merged =
                reducedParallel.reduce(state.finalReducer);
        blackhole.consume(merged);

        java.lang.Integer result = merged.blockingFirst();
        blackhole.consume(result);
    }
}