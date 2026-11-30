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
        @Param({"1", "1024", "1048576"})
        public int itemCount;

        @Param({"1", "2", "4", "8"})
        public int parallelism;

        public int schedulerThreads;
        public int bufferSize;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public java.util.concurrent.ExecutorService executor;
        public java.util.List<java.lang.Integer> items;
        public io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Action completionAction;
        public io.reactivex.rxjava3.functions.Consumer<java.lang.Integer> consumer;

        @Setup(Level.Trial)
        public void setup() {
            schedulerThreads = java.lang.Math.max(1, parallelism);
            bufferSize = io.reactivex.rxjava3.core.Flowable.bufferSize();
            executor = java.util.concurrent.Executors.newFixedThreadPool(schedulerThreads);
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.from(executor);

            items = new java.util.ArrayList<java.lang.Integer>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                items.add(i);
            }

            source = io.reactivex.rxjava3.core.Flowable.fromIterable(items).parallel(parallelism);

            completionAction = new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                }
            };
            consumer = new io.reactivex.rxjava3.functions.Consumer<java.lang.Integer>() {
                @Override
                public void accept(java.lang.Integer value) {
                }
            };
        }

        @org.openjdk.jmh.annotations.TearDown(Level.Trial)
        public void tearDown() {
            scheduler.shutdown();
            executor.shutdown();
        }
    }

    @Benchmark
    public void runOn(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<java.lang.Integer> runOnFlowable = state.source.runOn(state.scheduler);
        blackhole.consume(runOnFlowable);

        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> sequential = runOnFlowable.sequential(state.bufferSize);
        blackhole.consume(sequential);

        sequential.blockingSubscribe(
                new io.reactivex.rxjava3.functions.Consumer<java.lang.Integer>() {
                    @Override
                    public void accept(java.lang.Integer value) {
                        blackhole.consume(value);
                    }
                },
                new io.reactivex.rxjava3.functions.Consumer<java.lang.Throwable>() {
                    @Override
                    public void accept(java.lang.Throwable error) {
                        throw new RuntimeException(error);
                    }
                },
                new io.reactivex.rxjava3.functions.Action() {
                    @Override
                    public void run() {
                        blackhole.consume(state.itemCount);
                        blackhole.consume(state.parallelism);
                    }
                }
        );
    }
}