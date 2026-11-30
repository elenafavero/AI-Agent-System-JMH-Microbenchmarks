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
public class ParallelFlowableRunon_WithScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"1024", "65536"})
        public int itemCount;

        @Param({"2", "4"})
        public int parallelism;

        public java.lang.Integer[] boxedValues;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.core.Scheduler scheduler;

        @Setup(Level.Trial)
        public void setup() {
            boxedValues = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                boxedValues[i] = i + 1;
            }
            source = io.reactivex.rxjava3.core.Flowable.fromArray(boxedValues);
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
        }
    }

    @Benchmark
    public void runOn(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> parallel =
                state.source.parallel(state.parallelism);
        blackhole.consume(parallel);

        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> runOn =
                parallel.runOn(state.scheduler);
        blackhole.consume(runOn);

        java.lang.Integer result = runOn
                .reduce(new io.reactivex.rxjava3.functions.Supplier<java.lang.Integer>() {
                    @Override
                    public java.lang.Integer get() {
                        return 0;
                    }
                }, new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
                    @Override
                    public java.lang.Integer apply(java.lang.Integer sum, java.lang.Integer value) {
                        return sum + value;
                    }
                })
                .reduce(new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
                    @Override
                    public java.lang.Integer apply(java.lang.Integer sum, java.lang.Integer value) {
                        return sum + value;
                    }
                })
                .blockingFirst();

        blackhole.consume(result);
    }
}