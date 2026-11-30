package io.reactivex.rxjava3.subjects;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Group;
import org.openjdk.jmh.annotations.GroupThreads;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
public class PublishSubjectCreate_NoArgs {

    @State(Scope.Thread)
    public static class CreateState {
        @Param({"10", "100", "1000"})
        public int itemCount;

        public int baseValue;
        public java.lang.Integer[] values;

        @Setup
        public void setup() {
            baseValue = itemCount;
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = java.lang.Integer.valueOf(baseValue + i);
            }
        }
    }

    @State(Scope.Group)
    public static class ConcurrentState {
        @Param({"10", "100", "1000"})
        public int itemCount;

        public int baseValue;
        public java.lang.Integer[] values;
        public int index;

        @Setup
        public void setup() {
            baseValue = itemCount;
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = java.lang.Integer.valueOf(baseValue + i);
            }
            index = 0;
        }
    }

    @Benchmark
    public void create(CreateState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.PublishSubject<java.lang.Integer> subject =
                io.reactivex.rxjava3.subjects.PublishSubject.create();
        blackhole.consume(subject);
        blackhole.consume(subject.hasObservers());
        blackhole.consume(subject.hasComplete());
        blackhole.consume(subject.hasThrowable());
        blackhole.consume(state.values);
        blackhole.consume(state.baseValue);
    }

    @Benchmark
    @Group("publishSubjectCreate")
    @GroupThreads(1)
    public void createConcurrent(io.reactivex.rxjava3.subjects.PublishSubjectCreate_NoArgs.ConcurrentState state,
            org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.PublishSubject<java.lang.Integer> subject =
                io.reactivex.rxjava3.subjects.PublishSubject.create();
        blackhole.consume(subject);
        blackhole.consume(subject.hasObservers());
        blackhole.consume(subject.hasComplete());
        blackhole.consume(subject.hasThrowable());
        blackhole.consume(state.values);
        blackhole.consume(state.baseValue);
    }

    @Benchmark
    @Group("publishSubjectCreate")
    @GroupThreads(1)
    public void useSharedConcurrent(io.reactivex.rxjava3.subjects.PublishSubjectCreate_NoArgs.ConcurrentState state,
            org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer[] values = state.values;
        int idx = state.index;
        if (idx >= values.length) {
            idx = 0;
        }
        java.lang.Integer value = values[idx];
        state.index = idx + 1;
        blackhole.consume(value);
        blackhole.consume(values);
        blackhole.consume(state.baseValue);
    }
}