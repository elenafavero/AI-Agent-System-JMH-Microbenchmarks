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
public class CompletableSubscribeon_WithScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int taskCount;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Completable source;
        public int work;

        @Setup(Level.Trial)
        public void setup() {
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
            work = 1024;
            source = io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    int v = work;
                    if ((v & 1) == 0) {
                        work = v + 1;
                    } else {
                        work = v - 1;
                    }
                }
            });
        }
    }

    @Benchmark
    public void subscribeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.taskCount; i++) {
            io.reactivex.rxjava3.core.Completable result = state.source.subscribeOn(state.scheduler);
            blackhole.consume(state.source);
            blackhole.consume(state.scheduler);
            blackhole.consume(result);
            result.blockingAwait();
        }
        blackhole.consume(state.work);
    }
}