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
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class ReplaySubjectCleanupbuffer_NoArgs {

    @State(Scope.Benchmark)
    public static class PrebuiltState {
        @Param({"16", "256", "1024"})
        public int itemCount;

        @Param({"4", "32", "128"})
        public int maxSize;

        @Param({"32"})
        public int subjectPoolSize;

        public io.reactivex.rxjava3.subjects.ReplaySubject<Integer>[] replayReadySubjects;
        public io.reactivex.rxjava3.subjects.ReplaySubject<Integer>[] liveSubjects;
        public io.reactivex.rxjava3.subjects.ReplaySubject<Integer>[] completedSubjects;
        public io.reactivex.rxjava3.observers.TestObserver<Integer>[] liveObservers;
        public io.reactivex.rxjava3.observers.TestObserver<Integer>[] replayObservers;
        public int baseValue;

        @Setup(Level.Trial)
        @SuppressWarnings("unchecked")
        public void setup() {
            replayReadySubjects = (io.reactivex.rxjava3.subjects.ReplaySubject<Integer>[]) new io.reactivex.rxjava3.subjects.ReplaySubject[subjectPoolSize];
            liveSubjects = (io.reactivex.rxjava3.subjects.ReplaySubject<Integer>[]) new io.reactivex.rxjava3.subjects.ReplaySubject[subjectPoolSize];
            completedSubjects = (io.reactivex.rxjava3.subjects.ReplaySubject<Integer>[]) new io.reactivex.rxjava3.subjects.ReplaySubject[subjectPoolSize];
            liveObservers = (io.reactivex.rxjava3.observers.TestObserver<Integer>[]) new io.reactivex.rxjava3.observers.TestObserver[subjectPoolSize];
            replayObservers = (io.reactivex.rxjava3.observers.TestObserver<Integer>[]) new io.reactivex.rxjava3.observers.TestObserver[subjectPoolSize];
            baseValue = itemCount * 31 + maxSize * 17;

            for (int i = 0; i < subjectPoolSize; i++) {
                int offset = baseValue + i * (itemCount + 1);

                io.reactivex.rxjava3.subjects.ReplaySubject<Integer> replayReady =
                        io.reactivex.rxjava3.subjects.ReplaySubject.createWithSize(maxSize);
                for (int j = 0; j < itemCount; j++) {
                    replayReady.onNext(offset + j);
                }
                io.reactivex.rxjava3.observers.TestObserver<Integer> replayObserver =
                        new io.reactivex.rxjava3.observers.TestObserver<Integer>();
                replayReady.subscribe(replayObserver);

                io.reactivex.rxjava3.subjects.ReplaySubject<Integer> live =
                        io.reactivex.rxjava3.subjects.ReplaySubject.createWithSize(maxSize);
                io.reactivex.rxjava3.observers.TestObserver<Integer> liveObserver =
                        new io.reactivex.rxjava3.observers.TestObserver<Integer>();
                live.subscribe(liveObserver);
                for (int j = 0; j < itemCount; j++) {
                    live.onNext(offset + j);
                }

                io.reactivex.rxjava3.subjects.ReplaySubject<Integer> completed =
                        io.reactivex.rxjava3.subjects.ReplaySubject.createWithSize(maxSize);
                for (int j = 0; j < itemCount; j++) {
                    completed.onNext(offset + j);
                }
                completed.onComplete();

                replayReadySubjects[i] = replayReady;
                liveSubjects[i] = live;
                completedSubjects[i] = completed;
                liveObservers[i] = liveObserver;
                replayObservers[i] = replayObserver;
            }
        }
    }

    @State(Scope.Thread)
    public static class ThreadState {
        public int index;
    }

    @Benchmark
    public void cleanupBufferReplaySubscriber(PrebuiltState state, ThreadState threadState, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.ReplaySubject<Integer> subject =
                state.replayReadySubjects[threadState.index++ % state.subjectPoolSize];
        subject.cleanupBuffer();
        blackhole.consume(subject);
        blackhole.consume(subject.hasObservers());
        blackhole.consume(subject.hasValue());
        blackhole.consume(subject.getValue());
        blackhole.consume(state.replayObservers[(threadState.index - 1) % state.subjectPoolSize].values().size());
    }

    @Benchmark
    public void cleanupBufferLiveSubscriber(PrebuiltState state, ThreadState threadState, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.ReplaySubject<Integer> subject =
                state.liveSubjects[threadState.index++ % state.subjectPoolSize];
        subject.cleanupBuffer();
        blackhole.consume(subject);
        blackhole.consume(subject.hasObservers());
        blackhole.consume(subject.hasValue());
        blackhole.consume(subject.getValue());
        blackhole.consume(state.liveObservers[(threadState.index - 1) % state.subjectPoolSize].values().size());
    }

    @Benchmark
    public void cleanupBufferAfterCompletion(PrebuiltState state, ThreadState threadState, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.ReplaySubject<Integer> subject =
                state.completedSubjects[threadState.index++ % state.subjectPoolSize];
        subject.cleanupBuffer();
        blackhole.consume(subject);
        blackhole.consume(subject.hasObservers());
        blackhole.consume(subject.hasValue());
        blackhole.consume(subject.getValue());
        blackhole.consume(subject.hasComplete());
    }

    @State(Scope.Group)
    public static class ConcurrentState {
        @Param({"64", "512"})
        public int itemCount;

        @Param({"8", "64"})
        public int maxSize;

        public io.reactivex.rxjava3.subjects.ReplaySubject<Integer> subject;
        public io.reactivex.rxjava3.observers.TestObserver<Integer> observer;
        public java.util.concurrent.atomic.AtomicInteger producerValue;
        public int seed;

        @Setup(Level.Iteration)
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.ReplaySubject.createWithSize(maxSize);
            observer = new io.reactivex.rxjava3.observers.TestObserver<Integer>();
            subject.subscribe(observer);
            seed = itemCount * 13 + maxSize * 7;
            producerValue = new java.util.concurrent.atomic.AtomicInteger(seed);
            for (int i = 0; i < itemCount; i++) {
                subject.onNext(producerValue.getAndIncrement());
            }
        }
    }

    @Group("concurrent")
    @GroupThreads(1)
    @Benchmark
    public void producer(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int value = state.producerValue.getAndIncrement();
        state.subject.onNext(value);
        blackhole.consume(value);
        blackhole.consume(state.subject);
    }

    @Group("concurrent")
    @GroupThreads(1)
    @Benchmark
    public void cleanupBufferConcurrent(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.subject.cleanupBuffer();
        blackhole.consume(state.subject);
        blackhole.consume(state.subject.hasObservers());
        blackhole.consume(state.subject.hasValue());
        blackhole.consume(state.subject.getValue());
        blackhole.consume(state.observer.values().size());
    }
}