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
public class ParallelFlowableFilter_WithPredicate {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"2", "4"})
        public int parallelism;

        public java.lang.Integer[] values;
        public io.reactivex.rxjava3.functions.Predicate<java.lang.Integer> predicate;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> baselineParallel;
        public io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> filteredParallel;

        @Setup
        public void setup() {
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = java.lang.Integer.valueOf(i + 1);
            }

            predicate = new io.reactivex.rxjava3.functions.Predicate<java.lang.Integer>() {
                @Override
                public boolean test(java.lang.Integer t) {
                    return (t.intValue() & 1) == 0;
                }
            };

            source = io.reactivex.rxjava3.core.Flowable.fromArray(values);
            baselineParallel = source.parallel(parallelism);
            filteredParallel = baselineParallel.filter(predicate);
        }
    }

    @Benchmark
    public void filter(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> result =
                state.filteredParallel
                        .sequential()
                        .doOnNext(new io.reactivex.rxjava3.functions.Consumer<java.lang.Integer>() {
                            @Override
                            public void accept(java.lang.Integer t) {
                                blackhole.consume(t);
                            }
                        });

        blackhole.consume(result);

        java.lang.Long count = result.count().blockingGet();
        blackhole.consume(count);
    }
}