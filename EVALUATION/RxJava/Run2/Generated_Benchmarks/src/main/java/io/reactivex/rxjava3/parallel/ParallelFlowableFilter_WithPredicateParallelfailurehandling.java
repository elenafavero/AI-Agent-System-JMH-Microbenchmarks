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
public class ParallelFlowableFilter_WithPredicateParallelfailurehandling {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "128", "1024", "1048576"})
        public int itemCount;

        @Param({"1", "2", "4", "8"})
        public int parallelism;

        @Param({"ERROR", "SKIP", "STOP"})
        public String errorMode;

        public java.lang.Integer[] boxedValues;
        public io.reactivex.rxjava3.parallel.ParallelFailureHandling failureHandling;
        public io.reactivex.rxjava3.functions.Predicate<java.lang.Integer> predicate;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public org.reactivestreams.Subscriber<java.lang.Integer> subscriber;

        @Setup(Level.Trial)
        public void setup() {
            boxedValues = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                boxedValues[i] = java.lang.Integer.valueOf(i + 1);
            }

            failureHandling = io.reactivex.rxjava3.parallel.ParallelFailureHandling.valueOf(errorMode);
            source = io.reactivex.rxjava3.core.Flowable.fromArray(boxedValues);
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();

            predicate = new io.reactivex.rxjava3.functions.Predicate<java.lang.Integer>() {
                @Override
                public boolean test(java.lang.Integer v) {
                    return (v.intValue() & 1) == 0;
                }
            };
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallel =
                state.source.parallel(state.parallelism).runOn(state.scheduler);
        blackhole.consume(parallel);

        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> filtered =
                parallel.filter(state.predicate, state.failureHandling);
        blackhole.consume(filtered);

        filtered
                .sequential()
                .blockingSubscribe(new io.reactivex.rxjava3.functions.Consumer<java.lang.Integer>() {
                    @Override
                    public void accept(java.lang.Integer value) {
                        blackhole.consume(value);
                    }
                });
    }
}