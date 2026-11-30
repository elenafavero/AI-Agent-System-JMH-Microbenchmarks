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
public class ReplaySubjectHasobservers_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"1", "16"})
        public int replayedItemCount;

        public int observerCount;
        public int value;
        public io.reactivex.rxjava3.subjects.ReplaySubject<Integer> subject;
        public java.util.List<io.reactivex.rxjava3.disposables.Disposable> subscriptions;

        @Setup
        public void setup() {
            observerCount = itemCount;
            value = itemCount;
            subject = io.reactivex.rxjava3.subjects.ReplaySubject.create();
            subscriptions = new java.util.ArrayList<io.reactivex.rxjava3.disposables.Disposable>(observerCount);
            for (int i = 0; i < replayedItemCount; i++) {
                subject.onNext(value + i);
            }
            for (int i = 0; i < observerCount; i++) {
                io.reactivex.rxjava3.disposables.Disposable disposable = subject.subscribe();
                subscriptions.add(disposable);
            }
        }
    }

    @State(Scope.Group)
    public static class ConcurrentState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"1", "16"})
        public int replayedItemCount;

        public int observerCount;
        public int value;
        public io.reactivex.rxjava3.subjects.ReplaySubject<Integer> subject;
        public java.util.concurrent.atomic.AtomicReference<io.reactivex.rxjava3.disposables.Disposable> lastSubscription;

        @Setup
        public void setup() {
            observerCount = itemCount;
            value = itemCount;
            subject = io.reactivex.rxjava3.subjects.ReplaySubject.create();
            lastSubscription = new java.util.concurrent.atomic.AtomicReference<io.reactivex.rxjava3.disposables.Disposable>();
            for (int i = 0; i < replayedItemCount; i++) {
                subject.onNext(value + i);
            }
            for (int i = 0; i < observerCount; i++) {
                io.reactivex.rxjava3.disposables.Disposable disposable = subject.subscribe();
                io.reactivex.rxjava3.disposables.Disposable previous = lastSubscription.getAndSet(disposable);
                if (previous != null) {
                    previous.dispose();
                }
            }
        }
    }

    @Benchmark
    public void hasObservers(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        boolean result = state.subject.hasObservers();
        blackhole.consume(state.subject);
        blackhole.consume(state.subscriptions);
        blackhole.consume(state.value);
        blackhole.consume(result);
    }

    @Benchmark
    @Group("hasObserversConcurrent")
    @GroupThreads(1)
    public void queryHasObservers(org.openjdk.jmh.infra.Blackhole blackhole, ConcurrentState state) {
        boolean result = state.subject.hasObservers();
        blackhole.consume(state.subject);
        blackhole.consume(state.lastSubscription);
        blackhole.consume(result);
    }

    @Benchmark
    @Group("hasObserversConcurrent")
    @GroupThreads(1)
    public void subscribeObserver(org.openjdk.jmh.infra.Blackhole blackhole, ConcurrentState state) {
        io.reactivex.rxjava3.disposables.Disposable disposable = state.subject.subscribe();
        io.reactivex.rxjava3.disposables.Disposable previous = state.lastSubscription.getAndSet(disposable);
        if (previous != null) {
            previous.dispose();
        }
        blackhole.consume(previous);
        blackhole.consume(disposable);
        blackhole.consume(state.subject);
    }
}