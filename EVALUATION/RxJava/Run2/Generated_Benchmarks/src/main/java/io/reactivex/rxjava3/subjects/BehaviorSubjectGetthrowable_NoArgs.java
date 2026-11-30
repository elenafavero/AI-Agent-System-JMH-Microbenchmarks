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
public class BehaviorSubjectGetthrowable_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"16", "256"})
        public int itemCount;

        public io.reactivex.rxjava3.subjects.BehaviorSubject<java.lang.Integer> erroredSubject;
        public io.reactivex.rxjava3.subjects.BehaviorSubject<java.lang.Integer> completedSubject;
        public io.reactivex.rxjava3.subjects.BehaviorSubject<java.lang.Integer> activeSubject;

        public int baseValue;
        public java.lang.String errorMessage;

        @Setup
        public void setup() {
            baseValue = 123;
            errorMessage = "benchmark-error";

            erroredSubject = io.reactivex.rxjava3.subjects.BehaviorSubject.create();
            completedSubject = io.reactivex.rxjava3.subjects.BehaviorSubject.create();
            activeSubject = io.reactivex.rxjava3.subjects.BehaviorSubject.create();

            for (int i = 0; i < itemCount; i++) {
                int value = baseValue + i;
                erroredSubject.onNext(value);
                completedSubject.onNext(value);
                activeSubject.onNext(value);
            }

            erroredSubject.onError(new java.lang.IllegalStateException(errorMessage));
            completedSubject.onComplete();
        }
    }

    @Benchmark
    public void getThrowableErrored(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Throwable result = state.erroredSubject.getThrowable();
        blackhole.consume(result);
    }

    @Benchmark
    public void getThrowableCompleted(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Throwable result = state.completedSubject.getThrowable();
        blackhole.consume(result);
    }

    @Benchmark
    public void getThrowableActive(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Throwable result = state.activeSubject.getThrowable();
        blackhole.consume(result);
    }
}