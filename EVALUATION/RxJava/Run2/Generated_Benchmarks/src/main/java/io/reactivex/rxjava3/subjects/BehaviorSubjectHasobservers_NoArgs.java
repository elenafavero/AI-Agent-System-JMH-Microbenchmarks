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
public class BehaviorSubjectHasobservers_NoArgs {

    @State(Scope.Group)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int observerCount;

        public io.reactivex.rxjava3.subjects.BehaviorSubject<Integer> subject;
        public java.util.List<io.reactivex.rxjava3.disposables.Disposable> disposables;
        public int inputValue;

        @Setup
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.BehaviorSubject.create();
            disposables = new java.util.ArrayList<>(observerCount);
            inputValue = observerCount + 1;
            for (int i = 0; i < observerCount; i++) {
                io.reactivex.rxjava3.observers.DisposableObserver<Integer> observer =
                    new io.reactivex.rxjava3.observers.DisposableObserver<Integer>() {
                        @Override
                        public void onNext(Integer t) {
                        }

                        @Override
                        public void onError(Throwable e) {
                        }

                        @Override
                        public void onComplete() {
                        }
                    };
                subject.subscribe(observer);
                disposables.add(observer);
            }
            subject.onNext(inputValue);
        }
    }

    @Benchmark
    @Group("hasObservers")
    @GroupThreads(1)
    public void hasObservers(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        boolean result = state.subject.hasObservers();
        blackhole.consume(result);
        blackhole.consume(state.subject);
    }

    @Benchmark
    @Group("hasObservers")
    @GroupThreads(1)
    public void emit(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        state.subject.onNext(state.inputValue);
        blackhole.consume(state.inputValue);
        blackhole.consume(state.subject);
    }
}