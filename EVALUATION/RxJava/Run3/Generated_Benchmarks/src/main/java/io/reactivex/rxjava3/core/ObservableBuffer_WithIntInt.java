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
public class ObservableBuffer_WithIntInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"8", "32"})
        public int count;

        @Param({"4", "16"})
        public int skip;

        public Integer[] items;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            items = new Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                items[i] = i + 1;
            }
            source = io.reactivex.rxjava3.core.Observable.fromArray(items);
        }
    }

    @Benchmark
    public void buffer(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.util.List<java.lang.Integer>> buffered =
                state.source.buffer(state.count, state.skip);
        blackhole.consume(buffered);
        java.util.List<java.util.List<java.lang.Integer>> result = buffered.toList().blockingGet();
        blackhole.consume(result);
        for (java.util.List<java.lang.Integer> list : result) {
            blackhole.consume(list);
            for (java.lang.Integer value : list) {
                blackhole.consume(value);
            }
        }
    }
}