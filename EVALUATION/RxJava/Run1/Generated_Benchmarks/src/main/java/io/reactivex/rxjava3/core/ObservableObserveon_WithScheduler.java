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
public class ObservableObserveon_WithScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int[] values;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public io.reactivex.rxjava3.core.Scheduler scheduler;

        @Setup(Level.Trial)
        public void setup() {
            values = new int[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }
            source = io.reactivex.rxjava3.core.Observable.fromArray(toBoxed(values));
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();
        }

        private java.lang.Integer[] toBoxed(int[] input) {
            java.lang.Integer[] boxed = new java.lang.Integer[input.length];
            for (int i = 0; i < input.length; i++) {
                boxed[i] = input[i];
            }
            return boxed;
        }
    }

    @Benchmark
    public void observeOn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> observed =
                state.source.observeOn(state.scheduler);
        blackhole.consume(observed);

        java.util.List<java.lang.Integer> result = observed.toList().blockingGet();
        blackhole.consume(result);

        for (java.lang.Integer value : result) {
            blackhole.consume(value);
        }
    }
}