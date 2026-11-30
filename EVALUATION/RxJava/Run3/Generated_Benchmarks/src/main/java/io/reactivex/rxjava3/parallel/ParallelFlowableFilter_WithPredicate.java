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
public class ParallelFlowableFilter_WithPredicate {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1024", "65536"})
        public int itemCount;

        @Param({"2", "4", "8"})
        public int parallelism;

        public int predicateMask;
        public io.reactivex.rxjava3.functions.Predicate<java.lang.Integer> predicate;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            predicateMask = 1;
            predicate = new io.reactivex.rxjava3.functions.Predicate<java.lang.Integer>() {
                @Override
                public boolean test(java.lang.Integer value) {
                    return (value.intValue() & predicateMask) == 0;
                }
            };
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> filtered =
                state.source.parallel(state.parallelism).filter(state.predicate);
        blackhole.consume(filtered);
        filtered.sequential().blockingSubscribe(blackhole::consume);
    }
}