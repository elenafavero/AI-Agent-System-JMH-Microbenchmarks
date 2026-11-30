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
@State(Scope.Thread)
public class ParallelFlowableRunon_WithScheduler {

    @Param({"128"})
    public int itemCount;

    @Param({"2"})
    public int parallelism;

    @Param({"1"})
    public int work;

    public int startValue;

    public io.reactivex.rxjava3.core.Flowable<Integer> source;
    public io.reactivex.rxjava3.core.Scheduler scheduler;
    public io.reactivex.rxjava3.functions.Consumer<Integer> consumer;

    @Setup(Level.Trial)
    public void setup() {
        startValue = 1;
        source = io.reactivex.rxjava3.core.Flowable.range(startValue, itemCount);
        scheduler = io.reactivex.rxjava3.schedulers.Schedulers.from(java.util.concurrent.Executors.newFixedThreadPool(parallelism));
        consumer = new io.reactivex.rxjava3.functions.Consumer<Integer>() {
            @Override
            public void accept(Integer value) {
                int v = value;
                int r = v;
                for (int i = 0; i < work; i++) {
                    r = r * 1664525 + 1013904223 + i;
                    r ^= (r >>> 16);
                }
                if (r == Integer.MIN_VALUE) {
                    throw new IllegalStateException();
                }
            }
        };
    }

    @Benchmark
    public void baseline(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<Integer> parallel =
                source.parallel(parallelism);
        blackhole.consume(parallel);

        io.reactivex.rxjava3.core.Flowable<Integer> sequential =
                parallel.sequential();
        blackhole.consume(sequential);

        sequential.blockingSubscribe(new io.reactivex.rxjava3.functions.Consumer<Integer>() {
            @Override
            public void accept(Integer value) throws Throwable {
                int v = value;
                int r = v;
                for (int i = 0; i < work; i++) {
                    r = r * 1664525 + 1013904223 + i;
                    r ^= (r >>> 16);
                }
                blackhole.consume(r);
            }
        });
    }

    @Benchmark
    public void runOn(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<Integer> parallel =
                source.parallel(parallelism);
        blackhole.consume(parallel);

        io.reactivex.rxjava3.parallel.ParallelFlowable<Integer> runOnParallel =
                parallel.runOn(scheduler);
        blackhole.consume(runOnParallel);

        io.reactivex.rxjava3.core.Flowable<Integer> sequential =
                runOnParallel.sequential();
        blackhole.consume(sequential);

        sequential.blockingSubscribe(new io.reactivex.rxjava3.functions.Consumer<Integer>() {
            @Override
            public void accept(Integer value) throws Throwable {
                int v = value;
                int r = v;
                for (int i = 0; i < work; i++) {
                    r = r * 1664525 + 1013904223 + i;
                    r ^= (r >>> 16);
                }
                blackhole.consume(r);
            }
        });
    }
}