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
public class CompletableAndthen_WithMaybesource {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int[] values;
        public int terminalValue;
        public int completionIndex;
        public int maybeIndex;
        public io.reactivex.rxjava3.functions.Action completionAction;
        public java.util.concurrent.Callable<java.lang.Integer> maybeCallable;
        public io.reactivex.rxjava3.core.Completable completable;
        public io.reactivex.rxjava3.core.MaybeSource<java.lang.Integer> next;
        public io.reactivex.rxjava3.core.Maybe<java.lang.Integer> result;

        @Setup(Level.Trial)
        public void setup() {
            values = new int[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }
            terminalValue = values[itemCount - 1];
            completionIndex = itemCount / 3;
            maybeIndex = (itemCount * 2) / 3;

            completionAction = new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    values[completionIndex] = values[completionIndex] + 1;
                }
            };

            maybeCallable = new java.util.concurrent.Callable<java.lang.Integer>() {
                @Override
                public java.lang.Integer call() {
                    int v = values[maybeIndex];
                    values[maybeIndex] = v ^ terminalValue;
                    return values[maybeIndex];
                }
            };

            completable = io.reactivex.rxjava3.core.Completable.fromAction(completionAction);
            next = io.reactivex.rxjava3.core.Maybe.fromCallable(maybeCallable);
            result = completable.andThen(next);
        }
    }

    @Benchmark
    public void andThen(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        blackhole.consume(state.completionAction);
        blackhole.consume(state.maybeCallable);
        blackhole.consume(state.completable);
        blackhole.consume(state.next);
        blackhole.consume(state.result);

        java.lang.Integer v = state.result.blockingGet();

        blackhole.consume(v);
        blackhole.consume(state.values[state.completionIndex]);
        blackhole.consume(state.values[state.maybeIndex]);
    }
}