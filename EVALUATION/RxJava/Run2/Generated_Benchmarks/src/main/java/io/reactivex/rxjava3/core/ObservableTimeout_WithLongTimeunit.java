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
public class ObservableTimeout_WithLongTimeunit {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        @Param({"1", "5"})
        public long timeout;

        public java.util.concurrent.TimeUnit unit;
        public Observable<Integer> source;
        public Integer[] values;

        @Setup(Level.Trial)
        public void setup() {
            unit = java.util.concurrent.TimeUnit.DAYS;
            values = new Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }
            source = Observable.fromArray(values);
        }
    }

    @Benchmark
    public void timeout(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        Observable<Integer> timed = state.source.timeout(state.timeout, state.unit);
        blackhole.consume(timed);
        java.util.List<Integer> result = timed.toList().blockingGet();
        blackhole.consume(result);
        for (Integer v : result) {
            blackhole.consume(v);
        }
    }
}