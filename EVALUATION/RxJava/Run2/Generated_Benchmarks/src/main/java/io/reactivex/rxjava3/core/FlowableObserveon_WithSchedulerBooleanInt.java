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
public class FlowableObserveon_WithSchedulerBooleanInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"true", "false"})
        public boolean delayError;

        @Param({"16", "128"})
        public int bufferSize;

        public int startValue;
        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Flowable<Integer> flowable;

        @Setup(Level.Trial)
        public void setup() {
            startValue = 1;
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
            flowable = io.reactivex.rxjava3.core.Flowable.range(startValue, itemCount);
        }
    }

    @Benchmark
    public void observeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<Integer> observed =
                state.flowable.observeOn(state.scheduler, state.delayError, state.bufferSize);
        blackhole.consume(observed);
        java.util.List<Integer> values = observed.toList().blockingGet();
        blackhole.consume(values);
    }
}