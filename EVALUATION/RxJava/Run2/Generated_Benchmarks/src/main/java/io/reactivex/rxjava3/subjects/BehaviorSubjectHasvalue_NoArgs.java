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
public class BehaviorSubjectHasvalue_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.subjects.BehaviorSubject<java.lang.Integer> subject;
        public int baseValue;

        @Setup
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.BehaviorSubject.create();
            baseValue = itemCount;
            for (int i = 0; i < itemCount; i++) {
                subject.onNext(baseValue + i);
            }
        }
    }

    @Benchmark
    public void hasValue(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.subject.hasValue();
        blackhole.consume(state.subject);
        blackhole.consume(result);
    }

    @Group("concurrentHasValue")
    @GroupThreads(1)
    @Benchmark
    public void writer(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.subject.onNext(state.baseValue);
        blackhole.consume(state.subject);
        blackhole.consume(state.baseValue);
    }

    @Group("concurrentHasValue")
    @GroupThreads(3)
    @Benchmark
    public void reader(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.subject.hasValue();
        blackhole.consume(state.subject);
        blackhole.consume(result);
    }
}