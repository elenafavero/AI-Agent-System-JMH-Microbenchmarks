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
public class AsyncSubjectHasvalue_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"empty", "active", "completed", "error"})
        public java.lang.String stateKind;

        public io.reactivex.rxjava3.subjects.AsyncSubject<java.lang.Integer> subject;
        public int value;

        @Setup
        public void setup() {
            io.reactivex.rxjava3.subjects.AsyncSubject<java.lang.Integer> localSubject =
                    io.reactivex.rxjava3.subjects.AsyncSubject.create();
            int last = 0;

            if ("active".equals(stateKind) || "completed".equals(stateKind) || "error".equals(stateKind)) {
                for (int i = 0; i < itemCount; i++) {
                    last = i + 1;
                    localSubject.onNext(java.lang.Integer.valueOf(last));
                }
            }

            if ("completed".equals(stateKind)) {
                localSubject.onComplete();
            } else if ("error".equals(stateKind)) {
                localSubject.onError(new java.lang.IllegalStateException("benchmark-" + itemCount));
            }

            subject = localSubject;
            value = last;
        }
    }

    @State(Scope.Group)
    public static class GroupState {
        @Param({"10", "1000"})
        public int itemCount;

        public volatile io.reactivex.rxjava3.subjects.AsyncSubject<java.lang.Integer> subject;
        public volatile boolean completed;
        public int nextValue;

        @Setup
        public void setup() {
            io.reactivex.rxjava3.subjects.AsyncSubject<java.lang.Integer> localSubject =
                    io.reactivex.rxjava3.subjects.AsyncSubject.create();
            int last = 0;
            for (int i = 0; i < itemCount; i++) {
                last = i + 1;
                localSubject.onNext(java.lang.Integer.valueOf(last));
            }
            subject = localSubject;
            completed = false;
            nextValue = last;
        }
    }

    @Benchmark
    public void hasValue(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        boolean result = state.subject.hasValue();
        blackhole.consume(state.subject);
        blackhole.consume(result);
        blackhole.consume(state.value);
        blackhole.consume(state.stateKind);
    }

    @Benchmark
    @Group("asyncSubjectHasValue")
    @GroupThreads(1)
    public void reader(org.openjdk.jmh.infra.Blackhole blackhole, GroupState state) {
        io.reactivex.rxjava3.subjects.AsyncSubject<java.lang.Integer> localSubject = state.subject;
        boolean result = localSubject.hasValue();
        blackhole.consume(localSubject);
        blackhole.consume(result);
        blackhole.consume(state.completed);
        blackhole.consume(state.nextValue);
    }

    @Benchmark
    @Group("asyncSubjectHasValue")
    @GroupThreads(1)
    public void writer(org.openjdk.jmh.infra.Blackhole blackhole, GroupState state) {
        io.reactivex.rxjava3.subjects.AsyncSubject<java.lang.Integer> localSubject = state.subject;

        if (!state.completed) {
            int next = state.nextValue + 1;
            java.lang.Integer boxed = java.lang.Integer.valueOf(next);
            localSubject.onNext(boxed);
            state.nextValue = next;
            if (next >= state.itemCount * 2) {
                localSubject.onComplete();
                state.completed = true;
            }
            blackhole.consume(boxed);
        } else {
            io.reactivex.rxjava3.subjects.AsyncSubject<java.lang.Integer> replacement =
                    io.reactivex.rxjava3.subjects.AsyncSubject.create();
            int seed = state.nextValue;
            for (int i = 0; i < state.itemCount; i++) {
                seed++;
                replacement.onNext(java.lang.Integer.valueOf(seed));
            }
            state.subject = replacement;
            state.nextValue = seed;
            state.completed = false;
            blackhole.consume(replacement);
        }

        blackhole.consume(localSubject);
        blackhole.consume(state.subject);
        blackhole.consume(state.completed);
        blackhole.consume(state.nextValue);
    }
}