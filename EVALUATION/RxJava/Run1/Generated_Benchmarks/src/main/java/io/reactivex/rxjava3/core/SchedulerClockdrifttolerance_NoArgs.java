package io.reactivex.rxjava3.core;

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
import org.openjdk.jmh.infra.Blackhole;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class SchedulerClockdrifttolerance_NoArgs {

    @Param({"32", "256", "1024"})
    int taskCount;

    long toleranceBaseline;

    @Setup
    public void setup() {
        toleranceBaseline = io.reactivex.rxjava3.core.Scheduler.clockDriftTolerance();
    }

    @Benchmark
    public void clockDriftTolerance(org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < taskCount; i++) {
            blackhole.consume(io.reactivex.rxjava3.core.Scheduler.clockDriftTolerance());
        }
    }

    @Benchmark
    public void baselineCachedTolerance(org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < taskCount; i++) {
            blackhole.consume(toleranceBaseline);
        }
    }
}