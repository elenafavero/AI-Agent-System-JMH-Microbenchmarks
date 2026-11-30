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
public class SchedulersNewthread_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int taskCount;

        public int baseValue;
        public java.util.List<java.lang.Integer> values;

        @Setup(Level.Trial)
        public void setup() {
            baseValue = 123;
            values = new java.util.ArrayList<>(taskCount);
            for (int i = 0; i < taskCount; i++) {
                values.add(java.lang.Integer.valueOf(baseValue + i));
            }
        }
    }

    @Benchmark
    public void newThread(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Scheduler scheduler = io.reactivex.rxjava3.schedulers.Schedulers.newThread();
        blackhole.consume(scheduler);
    }
}