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
public class TestSchedulerCreateworker_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "100"})
        public int operations;

        public io.reactivex.rxjava3.schedulers.TestScheduler scheduler;

        @Setup
        public void setup() {
            scheduler = new io.reactivex.rxjava3.schedulers.TestScheduler();
        }
    }

    @Benchmark
    public void createWorker(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.operations; i++) {
            io.reactivex.rxjava3.core.Scheduler.Worker worker = state.scheduler.createWorker();
            blackhole.consume(worker);
            worker.dispose();
            blackhole.consume(worker);
        }
    }
}