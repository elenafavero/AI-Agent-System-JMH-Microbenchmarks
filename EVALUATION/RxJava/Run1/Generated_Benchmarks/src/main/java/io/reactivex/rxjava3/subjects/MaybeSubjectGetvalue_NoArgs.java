package io.reactivex.rxjava3.subjects;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MaybeSubjectGetvalue_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "256"})
        public int itemCount;

        public io.reactivex.rxjava3.subjects.MaybeSubject<java.lang.Integer> terminatedSubject;
        public io.reactivex.rxjava3.subjects.MaybeSubject<java.lang.Integer> nonTerminatedSubject;
        public int value;

        @Setup
        public void setup() {
            value = itemCount;
            terminatedSubject = io.reactivex.rxjava3.subjects.MaybeSubject.create();
            nonTerminatedSubject = io.reactivex.rxjava3.subjects.MaybeSubject.create();
            terminatedSubject.onSuccess(value);
        }
    }

    @Benchmark
    public void getValueTerminated(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.MaybeSubject<java.lang.Integer> subject = state.terminatedSubject;
        blackhole.consume(subject);
        java.lang.Integer result = subject.getValue();
        blackhole.consume(result);
    }

    @Benchmark
    public void getValueNonTerminated(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.MaybeSubject<java.lang.Integer> subject = state.nonTerminatedSubject;
        blackhole.consume(subject);
        java.lang.Integer result = subject.getValue();
        blackhole.consume(result);
    }
}