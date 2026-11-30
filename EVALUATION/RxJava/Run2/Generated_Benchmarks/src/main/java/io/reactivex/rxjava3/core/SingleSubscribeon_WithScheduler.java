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
public class SingleSubscribeon_WithScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"1", "10", "1000"})
        public int itemCount;

        @Param({"1", "2", "8"})
        public int schedulerParallelism;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public java.util.concurrent.ExecutorService executor;
        public int[] values;

        @Setup(Level.Trial)
        public void setup() {
            executor = java.util.concurrent.Executors.newFixedThreadPool(schedulerParallelism);
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.from(executor);
            values = new int[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }
        }

        @org.openjdk.jmh.annotations.TearDown(Level.Trial)
        public void tearDown() {
            executor.shutdown();
        }
    }

    @Benchmark
    public void subscribeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Single<java.lang.Integer> single =
            io.reactivex.rxjava3.core.Single.fromCallable(new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    int sum = 0;
                    for (int value : state.values) {
                        sum += value;
                        blackhole.consume(sum);
                    }
                    return sum;
                }
            }).subscribeOn(state.scheduler);

        java.lang.Integer result = single.blockingGet();
        blackhole.consume(single);
        blackhole.consume(result);
    }
}