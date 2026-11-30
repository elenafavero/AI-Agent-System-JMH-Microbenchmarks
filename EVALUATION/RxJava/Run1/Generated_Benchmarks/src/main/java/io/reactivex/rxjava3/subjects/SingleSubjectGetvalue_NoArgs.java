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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class SingleSubjectGetvalue_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "256"})
        public int value;

        public io.reactivex.rxjava3.subjects.SingleSubject<java.lang.Integer> terminatedSubject;
        public io.reactivex.rxjava3.subjects.SingleSubject<java.lang.Integer> nonTerminatedSubject;

        @Setup
        public void setup() {
            terminatedSubject = io.reactivex.rxjava3.subjects.SingleSubject.create();
            nonTerminatedSubject = io.reactivex.rxjava3.subjects.SingleSubject.create();
            terminatedSubject.onSuccess(value);
        }
    }

    @Benchmark
    public void getValueTerminated(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer result = state.terminatedSubject.getValue();
        blackhole.consume(result);
    }

    @Benchmark
    public void getValueNonTerminated(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer result = state.nonTerminatedSubject.getValue();
        blackhole.consume(result);
    }
}