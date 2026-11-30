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
public class ReplaySubjectGetvalue_NoArgs {

    @State(Scope.Thread)
    public static class GetValueState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;
        public io.reactivex.rxjava3.subjects.ReplaySubject<java.lang.Integer> subject;

        @Setup(Level.Trial)
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.ReplaySubject.create();
            baseValue = 123;
            for (int i = 0; i < itemCount; i++) {
                subject.onNext(baseValue + i);
            }
        }
    }

    @State(Scope.Group)
    public static class ConcurrentState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;
        public java.util.concurrent.atomic.AtomicInteger nextValue;
        public io.reactivex.rxjava3.subjects.ReplaySubject<java.lang.Integer> subject;

        @Setup(Level.Iteration)
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.ReplaySubject.create();
            baseValue = 123;
            nextValue = new java.util.concurrent.atomic.AtomicInteger(baseValue + itemCount);
            for (int i = 0; i < itemCount; i++) {
                subject.onNext(baseValue + i);
            }
        }
    }

    @Benchmark
    public void getValue(GetValueState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer value = state.subject.getValue();
        blackhole.consume(value);
    }

    @Benchmark
    @Group("concurrentGetValue")
    @GroupThreads(1)
    public void writer(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer value = java.lang.Integer.valueOf(state.nextValue.getAndIncrement());
        blackhole.consume(value);
        state.subject.onNext(value);
    }

    @Benchmark
    @Group("concurrentGetValue")
    @GroupThreads(3)
    public void reader(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer value = state.subject.getValue();
        blackhole.consume(value);
    }
}