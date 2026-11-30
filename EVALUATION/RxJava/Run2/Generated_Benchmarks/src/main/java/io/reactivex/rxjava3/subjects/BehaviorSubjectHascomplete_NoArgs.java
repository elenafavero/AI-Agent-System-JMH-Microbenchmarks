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
public class BehaviorSubjectHascomplete_NoArgs {

    @State(Scope.Thread)
    public static class CompletedState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.subjects.BehaviorSubject<Integer> subject;
        public int inputValue;

        @Setup
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.BehaviorSubject.create();
            inputValue = 1;
            for (int i = 0; i < itemCount; i++) {
                subject.onNext(inputValue + i);
            }
            subject.onComplete();
        }
    }

    @State(Scope.Group)
    public static class ConcurrentState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.subjects.BehaviorSubject<Integer> subject;
        public int inputValue;

        @Setup
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.BehaviorSubject.create();
            inputValue = 1;
            for (int i = 0; i < itemCount; i++) {
                subject.onNext(inputValue + i);
            }
        }
    }

    @Benchmark
    public void hasComplete_completed(CompletedState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.BehaviorSubject<Integer> subject = state.subject;
        blackhole.consume(subject);
        boolean result = subject.hasComplete();
        blackhole.consume(result);
    }

    @Benchmark
    @Group("concurrentHasComplete")
    @GroupThreads(1)
    public void complete(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.BehaviorSubject<Integer> subject = state.subject;
        blackhole.consume(subject);
        subject.onComplete();
        blackhole.consume(subject.hasComplete());
    }

    @Benchmark
    @Group("concurrentHasComplete")
    @GroupThreads(3)
    public void hasComplete_concurrent(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.BehaviorSubject<Integer> subject = state.subject;
        blackhole.consume(subject);
        boolean result = subject.hasComplete();
        blackhole.consume(result);
    }
}