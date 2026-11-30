package io.reactivex.rxjava3.schedulers;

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
@State(Scope.Benchmark)
public class TestSchedulerAdvancetimeby_WithLongTimeunit {

    @Param({"10", "1000"})
    public long delayTime;

    @Param({"SECONDS", "MINUTES"})
    public String timeUnitName;

    @Param({"100", "1000"})
    public int scheduledTaskCount;

    public io.reactivex.rxjava3.schedulers.TestScheduler scheduler;
    public java.util.concurrent.TimeUnit timeUnit;
    public int taskValue;

    @Setup(Level.Trial)
    public void setup() {
        timeUnit = java.util.concurrent.TimeUnit.valueOf(timeUnitName);
        taskValue = 1;
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        scheduler = new io.reactivex.rxjava3.schedulers.TestScheduler();
        io.reactivex.rxjava3.core.Scheduler.Worker worker = scheduler.createWorker();
        for (int i = 0; i < scheduledTaskCount; i++) {
            worker.schedule(new java.lang.Runnable() {
                @Override
                public void run() {
                    taskValue++;
                }
            }, delayTime, timeUnit);
        }
    }

    @Benchmark
    public void advanceTimeBy(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(scheduler);
        blackhole.consume(timeUnit);
        blackhole.consume(delayTime);
        scheduler.advanceTimeBy(delayTime, timeUnit);
        blackhole.consume(taskValue);
        blackhole.consume(scheduler.now(java.util.concurrent.TimeUnit.NANOSECONDS));
    }
}