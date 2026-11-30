package io.reactivex.rxjava3.schedulers;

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
public class SchedulersIo_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100"})
        public int taskCount;

        public int[] values;
        public io.reactivex.rxjava3.core.Scheduler[] schedulers;

        @Setup
        public void setup() {
            this.values = new int[taskCount];
            for (int i = 0; i < taskCount; i++) {
                this.values[i] = i + 1;
            }

            this.schedulers = new io.reactivex.rxjava3.core.Scheduler[taskCount];
            for (int i = 0; i < taskCount; i++) {
                this.schedulers[i] = io.reactivex.rxjava3.schedulers.Schedulers.io();
            }
        }
    }

    @Benchmark
    public void io(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        for (int i = 0; i < state.taskCount; i++) {
            io.reactivex.rxjava3.core.Scheduler scheduler = io.reactivex.rxjava3.schedulers.Schedulers.io();
            blackhole.consume(scheduler);

            int value = state.values[i];
            blackhole.consume(value);

            io.reactivex.rxjava3.core.Scheduler preloaded = state.schedulers[i];
            blackhole.consume(preloaded);

            blackhole.consume(scheduler == preloaded);
            blackhole.consume(System.identityHashCode(scheduler));
        }
    }
}