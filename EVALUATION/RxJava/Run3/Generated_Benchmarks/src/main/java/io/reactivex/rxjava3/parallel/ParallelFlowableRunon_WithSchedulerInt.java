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
public class ParallelFlowableRunon_WithSchedulerInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"16", "64"})
        public int prefetch;

        @Param({"2", "4"})
        public int parallelism;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public java.util.List<Integer> items;
        public io.reactivex.rxjava3.core.Flowable<Integer> source;
        public io.reactivex.rxjava3.parallel.ParallelFlowable<Integer> parallelSource;

        @Setup(Level.Trial)
        public void setup() {
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
        }

        @Setup(Level.Iteration)
        public void setupItems() {
            items = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                items.add(i + 1);
            }
            source = io.reactivex.rxjava3.core.Flowable.fromIterable(items);
            parallelSource = source.parallel(parallelism);
        }
    }

    @Benchmark
    public void runOn(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<Integer> runOnParallel =
                state.parallelSource.runOn(state.scheduler, state.prefetch);
        blackhole.consume(runOnParallel);

        runOnParallel
                .sequential()
                .blockingSubscribe(blackhole::consume);
    }
}