package io.reactivex.rxjava3.subjects;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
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
public class BehaviorSubjectCreate_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @org.openjdk.jmh.annotations.Param({ "10", "1000" })
        public int itemCount;

        public java.lang.Integer[] values;
        public int index;

        @Setup
        public void setup() {
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = java.lang.Integer.valueOf(42 + i);
            }
            index = 0;
        }
    }

    @Benchmark
    public void create(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.BehaviorSubject<java.lang.Integer> subject =
            io.reactivex.rxjava3.subjects.BehaviorSubject.create();

        blackhole.consume(subject);

        java.lang.Integer value = state.values[state.index];
        state.index++;
        if (state.index == state.itemCount) {
            state.index = 0;
        }

        blackhole.consume(value);
        blackhole.consume(subject.hasObservers());
        blackhole.consume(subject.hasComplete());
        blackhole.consume(subject.hasThrowable());
        blackhole.consume(subject.getThrowable());
        blackhole.consume(subject.getValue());
        blackhole.consume(subject.hasValue());
    }
}