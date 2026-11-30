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
public class FlowableDistinct_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int[] values;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable;

        @Setup(Level.Trial)
        public void setup() {
            values = new int[itemCount];
            int modulo = Math.max(2, itemCount / 4);
            for (int i = 0; i < itemCount; i++) {
                values[i] = i % modulo;
            }
            flowable = io.reactivex.rxjava3.core.Flowable.fromArray(box(values));
        }

        private java.lang.Integer[] box(int[] source) {
            java.lang.Integer[] result = new java.lang.Integer[source.length];
            for (int i = 0; i < source.length; i++) {
                result[i] = java.lang.Integer.valueOf(source[i]);
            }
            return result;
        }
    }

    @Benchmark
    public void distinct(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> result = state.flowable.distinct();
        blackhole.consume(result);
        java.util.List<java.lang.Integer> values = result.toList().blockingGet();
        blackhole.consume(values);
    }
}