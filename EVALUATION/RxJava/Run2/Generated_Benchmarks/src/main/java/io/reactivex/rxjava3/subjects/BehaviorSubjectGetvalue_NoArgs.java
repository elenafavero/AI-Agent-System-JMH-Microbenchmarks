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
public class BehaviorSubjectGetvalue_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;
        public io.reactivex.rxjava3.subjects.BehaviorSubject<java.lang.Integer> subject;

        @Setup
        public void setup() {
            baseValue = 37;
            subject = io.reactivex.rxjava3.subjects.BehaviorSubject.createDefault(java.lang.Integer.valueOf(baseValue));
            for (int i = 1; i < itemCount; i++) {
                subject.onNext(java.lang.Integer.valueOf(baseValue + i));
            }
        }
    }

    @Benchmark
    public void getValue(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer value = state.subject.getValue();
        blackhole.consume(value);
    }
}