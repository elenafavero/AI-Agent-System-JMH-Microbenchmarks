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

        public int[] values;
        public int sink;
        public io.reactivex.rxjava3.functions.Action action;
        public io.reactivex.rxjava3.core.Completable completable;

        @Setup
        public void setup() {
            values = new int[actionWork];
            for (int i = 0; i < actionWork; i++) {
                values[i] = i + 1;
            }
            sink = 0;
            action = new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    int acc = sink;
                    for (int v : values) {
                        acc = (acc * 31) ^ v;
                    }
                    sink = acc;
                }
            };
            completable = io.reactivex.rxjava3.core.Completable.fromAction(action);
        }
    }

    @Benchmark
    public void fromActionAssembly(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.action);
        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.fromAction(state.action);
        blackhole.consume(completable);
    }

    @Benchmark
    public void fromActionExecution(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.completable);
        state.completable.blockingAwait();
        blackhole.consume(state.sink);
    }
}