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
public class ObservableTakelast_WithLongTimeunit {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"1", "100"})
        public long time;

        public java.util.concurrent.TimeUnit unit;
        public Observable<Integer> source;
        public Integer[] values;

        @Setup(Level.Trial)
        public void setup() {
            unit = java.util.concurrent.TimeUnit.SECONDS;
            values = new Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i;
            }
            source = Observable.fromArray(values);
        }
    }

    @Benchmark
    public void takeLast(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        Observable<Integer> observable = state.source.takeLast(state.time, state.unit);
        blackhole.consume(observable);
        java.util.List<Integer> result = observable.toList().blockingGet();
        blackhole.consume(result);
        for (Integer value : result) {
            blackhole.consume(value);
        }
    }
}