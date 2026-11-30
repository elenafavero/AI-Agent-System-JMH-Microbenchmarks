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
public class SchedulersTrampoline_NoArgs {

    @Param({"10", "100"})
    public int itemCount;

    public int inputValue;

    @Setup(Level.Trial)
    public void setup() {
        inputValue = 1;
    }

    @Benchmark
    public void trampolineScheduleDirect(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Scheduler scheduler = io.reactivex.rxjava3.schedulers.Schedulers.trampoline();
        blackhole.consume(scheduler);

        java.util.concurrent.atomic.AtomicInteger counter = new java.util.concurrent.atomic.AtomicInteger();
        blackhole.consume(counter);

        for (int i = 0; i < itemCount; i++) {
            io.reactivex.rxjava3.disposables.Disposable disposable = scheduler.scheduleDirect(new java.lang.Runnable() {
                @Override
                public void run() {
                    counter.addAndGet(inputValue);
                }
            });
            blackhole.consume(disposable);
        }

        blackhole.consume(counter.get());
    }
}