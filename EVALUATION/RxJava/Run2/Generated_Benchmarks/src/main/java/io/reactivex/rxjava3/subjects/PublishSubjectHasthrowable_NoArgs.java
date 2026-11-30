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
public class PublishSubjectHasthrowable_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.subjects.PublishSubject<java.lang.Integer> completedSubject;
        public io.reactivex.rxjava3.subjects.PublishSubject<java.lang.Integer> erroredSubject;
        public int baseValue;

        @Setup
        public void setup() {
            baseValue = 123;
            completedSubject = io.reactivex.rxjava3.subjects.PublishSubject.create();
            erroredSubject = io.reactivex.rxjava3.subjects.PublishSubject.create();

            for (int i = 0; i < itemCount; i++) {
                completedSubject.onNext(baseValue + i);
                erroredSubject.onNext(baseValue + i);
            }

            completedSubject.onComplete();
            erroredSubject.onError(new java.lang.IllegalStateException(java.lang.String.valueOf(baseValue + itemCount)));
        }
    }

    @Benchmark
    public void hasThrowableCompleted(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.completedSubject.hasThrowable();
        blackhole.consume(result);
    }

    @Benchmark
    public void hasThrowableErrored(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.erroredSubject.hasThrowable();
        blackhole.consume(result);
    }
}