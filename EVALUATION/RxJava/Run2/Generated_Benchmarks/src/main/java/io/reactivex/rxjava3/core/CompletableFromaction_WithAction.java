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
public class CompletableFromaction_WithAction {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int actionWork;

        public int counter;
        public int mask;
        public io.reactivex.rxjava3.functions.Action action;

        @Setup(Level.Trial)
        public void setup() {
            mask = actionWork - 1;
            counter = 0;
            action = new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    counter = (counter + 1) & mask;
                }
            };
        }
    }

    @Benchmark
    public void fromAction_execute(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.fromAction(state.action);
        blackhole.consume(completable);
        completable.blockingAwait();
        blackhole.consume(state.counter);
        blackhole.consume(state.mask);
        blackhole.consume(state.action);
    }
}