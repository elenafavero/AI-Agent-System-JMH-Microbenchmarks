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
public class MaybeSubjectHasvalue_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "256"})
        public int value;

        public io.reactivex.rxjava3.subjects.MaybeSubject<java.lang.Integer> subject;

        @Setup
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.MaybeSubject.create();
            subject.onSuccess(value);
        }
    }

    @Benchmark
    public void hasValue(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.subject.hasValue();
        blackhole.consume(result);
    }
}