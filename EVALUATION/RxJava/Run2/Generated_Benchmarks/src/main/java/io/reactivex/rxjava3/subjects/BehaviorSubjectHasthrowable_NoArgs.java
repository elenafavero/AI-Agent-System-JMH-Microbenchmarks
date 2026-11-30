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
public class BehaviorSubjectHasthrowable_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"64", "256"})
        public int itemCount;

        public io.reactivex.rxjava3.subjects.BehaviorSubject<java.lang.Integer> errorSubject;
        public io.reactivex.rxjava3.subjects.BehaviorSubject<java.lang.Integer> activeSubject;
        public int seedValue;

        @Setup(Level.Trial)
        public void setup() {
            seedValue = 123;
            errorSubject = io.reactivex.rxjava3.subjects.BehaviorSubject.createDefault(seedValue);
            activeSubject = io.reactivex.rxjava3.subjects.BehaviorSubject.createDefault(seedValue);

            for (int i = 0; i < itemCount; i++) {
                int value = seedValue + i;
                activeSubject.onNext(value);
                errorSubject.onNext(value);
            }

            errorSubject.onError(new java.lang.IllegalStateException("benchmark-" + itemCount));
        }
    }

    @Benchmark
    public void hasThrowableTerminated(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.errorSubject.hasThrowable();
        blackhole.consume(state.errorSubject);
        blackhole.consume(result);
    }

    @Benchmark
    public void hasThrowableActive(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.activeSubject.hasThrowable();
        blackhole.consume(state.activeSubject);
        blackhole.consume(result);
    }
}