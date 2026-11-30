package io.reactivex.rxjava3.subjects;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Group;
import org.openjdk.jmh.annotations.GroupThreads;
import org.openjdk.jmh.annotations.Level;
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
public class BehaviorSubjectHasvalue_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.subjects.BehaviorSubject<java.lang.Integer> subject;
        public int value;

        @Setup(Level.Trial)
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.BehaviorSubject.createDefault(java.lang.Integer.valueOf(1));
            value = itemCount;
            subject.onNext(java.lang.Integer.valueOf(value));
        }
    }

    @Benchmark
    public void hasValue(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        boolean result = state.subject.hasValue();
        blackhole.consume(result);
    }

    @Benchmark
    @Group("behaviorSubjectHasValue")
    @GroupThreads(1)
    public void reader(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        boolean result = state.subject.hasValue();
        blackhole.consume(result);
    }

    @Benchmark
    @Group("behaviorSubjectHasValue")
    @GroupThreads(1)
    public void writer(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        int next = state.value + 1;
        state.value = next;
        java.lang.Integer boxed = java.lang.Integer.valueOf(next);
        blackhole.consume(boxed);
        state.subject.onNext(boxed);
        blackhole.consume(state.subject);
    }
}