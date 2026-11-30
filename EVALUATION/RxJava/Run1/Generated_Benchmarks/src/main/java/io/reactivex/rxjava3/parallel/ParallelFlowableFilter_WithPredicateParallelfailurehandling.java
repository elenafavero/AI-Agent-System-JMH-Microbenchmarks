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
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"2", "4"})
        public int parallelism;

        @Param({"STOP", "RETRY"})
        public String failureHandlingName;

        public int[] values;
        public io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Predicate<java.lang.Integer> predicate;
        public io.reactivex.rxjava3.parallel.ParallelFailureHandling failureHandling;

        @Setup(Level.Trial)
        public void setup() {
            values = new int[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }

            source = io.reactivex.rxjava3.core.Flowable.fromArray(box(values)).parallel(parallelism);

            predicate = new io.reactivex.rxjava3.functions.Predicate<java.lang.Integer>() {
                @Override
                public boolean test(java.lang.Integer t) {
                    int v = t.intValue();
                    return (v & 1) == 0 || (v % 3) == 0;
                }
            };

            failureHandling = io.reactivex.rxjava3.parallel.ParallelFailureHandling.valueOf(failureHandlingName);
        }

        private static java.lang.Integer[] box(int[] input) {
            java.lang.Integer[] boxed = new java.lang.Integer[input.length];
            for (int i = 0; i < input.length; i++) {
                boxed[i] = java.lang.Integer.valueOf(input[i]);
            }
            return boxed;
        }
    }

    @Benchmark
    public void filter(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> filtered =
                state.source.filter(state.predicate, state.failureHandling);
        blackhole.consume(filtered);

        java.util.List<java.lang.Integer> result = filtered.sequential().toList().blockingGet();
        blackhole.consume(result);

        for (java.lang.Integer v : result) {
            blackhole.consume(v);
        }
    }
}