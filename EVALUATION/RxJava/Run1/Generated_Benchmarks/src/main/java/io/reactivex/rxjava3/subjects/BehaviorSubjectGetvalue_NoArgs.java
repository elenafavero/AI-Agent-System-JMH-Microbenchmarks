package io.reactivex.rxjava3.subjects;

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
public class BehaviorSubjectGetvalue_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.subjects.BehaviorSubject<java.lang.Integer> subject;
        public int baseValue;

        @Setup(Level.Trial)
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.BehaviorSubject.create();
            baseValue = 123;
            for (int i = 0; i < itemCount; i++) {
                subject.onNext(baseValue + i);
            }
        }
    }

    @Benchmark
    public void getValue(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer value = state.subject.getValue();
        blackhole.consume(value);
    }
}