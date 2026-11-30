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

        @Param({"1024", "65536"})
        public int itemCount;

        @Param({"8", "128"})
        public int prefetch;

        public int parallelism;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Flowable<Integer> source;
        public io.reactivex.rxjava3.parallel.ParallelFlowable<Integer> parallelSource;
        public int expectedSum;

        @Setup(Level.Trial)
        public void setup() {
            parallelism = Math.max(2, java.lang.Runtime.getRuntime().availableProcessors());
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            parallelSource = source.parallel(parallelism);
            expectedSum = ((itemCount + 1) * itemCount) / 2;
        }
    }

    @Benchmark
    public void runOn(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<Integer> runOnFlowable =
                state.parallelSource.runOn(state.scheduler, state.prefetch);
        blackhole.consume(runOnFlowable);

        java.util.concurrent.atomic.AtomicInteger sum = new java.util.concurrent.atomic.AtomicInteger();
        runOnFlowable
                .sequential()
                .blockingSubscribe(v -> {
                    blackhole.consume(v);
                    sum.addAndGet(v);
                });

        int result = sum.get();
        blackhole.consume(result);
        blackhole.consume(result == state.expectedSum);
    }
}