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
public class SchedulersSingle_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"1", "1000"})
        public int repetitions;

        public int offset;

        @Setup
        public void setup() {
            offset = (int)(System.nanoTime() & 1023);
        }
    }

    @Benchmark
    public void single(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Scheduler scheduler = null;

        for (int i = 0; i < state.repetitions; i++) {
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
            blackhole.consume(scheduler);
            blackhole.consume(i + state.offset);
        }

        blackhole.consume(scheduler);
    }
}