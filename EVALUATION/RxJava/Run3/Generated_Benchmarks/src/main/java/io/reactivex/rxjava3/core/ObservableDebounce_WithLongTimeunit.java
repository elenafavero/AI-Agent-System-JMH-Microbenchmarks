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
public class ObservableDebounce_WithLongTimeunit {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        @Param({"1", "10"})
        public long timeout;

        public java.util.concurrent.TimeUnit unit;
        public java.util.List<Integer> values;
        public io.reactivex.rxjava3.core.Observable<Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            unit = java.util.concurrent.TimeUnit.MILLISECONDS;
            values = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                values.add(i);
            }
            source = io.reactivex.rxjava3.core.Observable.fromIterable(values);
        }
    }

    @Benchmark
    public void debounce(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<Integer> debounced = state.source.debounce(state.timeout, state.unit);
        blackhole.consume(debounced);
        java.util.List<Integer> result = debounced.toList().blockingGet();
        blackhole.consume(result);
        for (Integer v : result) {
            blackhole.consume(v);
        }
    }
}