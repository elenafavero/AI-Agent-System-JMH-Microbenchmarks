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
public class PublishSubjectHasobservers_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int observerCount;

        public io.reactivex.rxjava3.subjects.PublishSubject<Integer> subject;
        public java.util.List<io.reactivex.rxjava3.disposables.Disposable> disposables;
        public Integer value;

        @Setup(Level.Iteration)
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.PublishSubject.create();
            disposables = new java.util.ArrayList<io.reactivex.rxjava3.disposables.Disposable>(observerCount);
            value = Integer.valueOf(observerCount);
            for (int i = 0; i < observerCount; i++) {
                io.reactivex.rxjava3.disposables.Disposable disposable =
                    subject.subscribeWith(new io.reactivex.rxjava3.observers.DisposableObserver<Integer>() {
                        @Override
                        public void onNext(Integer t) {
                        }

                        @Override
                        public void onError(Throwable e) {
                        }

                        @Override
                        public void onComplete() {
                        }
                    });
                disposables.add(disposable);
            }
        }
    }

    @Benchmark
    public void hasObservers(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        blackhole.consume(state.value);
        blackhole.consume(state.subject.hasObservers());
    }

    @Benchmark
    @Group("concurrentHasObservers")
    @GroupThreads(1)
    public void producer(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        Integer v = state.value;
        blackhole.consume(v);
        state.subject.onNext(v);
    }

    @Benchmark
    @Group("concurrentHasObservers")
    @GroupThreads(3)
    public void observerCheck(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        blackhole.consume(state.value);
        blackhole.consume(state.subject.hasObservers());
    }
}