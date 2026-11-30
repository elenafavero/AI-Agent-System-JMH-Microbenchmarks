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
public class CompletableSubjectCreate_NoArgs {

    @State(Scope.Thread)
    public static class CreateState {
        @Param({"16", "256"})
        public int batchSize;

        public io.reactivex.rxjava3.subjects.CompletableSubject[] subjects;

        @Setup
        public void setup() {
            subjects = new io.reactivex.rxjava3.subjects.CompletableSubject[batchSize];
        }
    }

    @State(Scope.Thread)
    public static class GroupState {
        @Param({"complete", "error"})
        public String terminalMode;

        public java.lang.Throwable error;

        @Setup
        public void setup() {
            error = new java.lang.IllegalStateException();
        }
    }

    @Benchmark
    public void create(CreateState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.CompletableSubject[] local = state.subjects;
        for (int i = 0; i < local.length; i++) {
            io.reactivex.rxjava3.subjects.CompletableSubject subject = io.reactivex.rxjava3.subjects.CompletableSubject.create();
            local[i] = subject;
            blackhole.consume(subject);
            blackhole.consume(subject.hasObservers());
            blackhole.consume(subject.hasComplete());
            blackhole.consume(subject.hasThrowable());
            blackhole.consume(subject.getThrowable());
        }
        blackhole.consume(local);
    }

    @Group("createTerminate")
    @GroupThreads(1)
    @Benchmark
    public void concurrentCreate(GroupState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.CompletableSubject created = io.reactivex.rxjava3.subjects.CompletableSubject.create();
        blackhole.consume(created);
        blackhole.consume(created.hasObservers());
        blackhole.consume(created.hasComplete());
        blackhole.consume(created.hasThrowable());
        blackhole.consume(created.getThrowable());
    }

    @Group("createTerminate")
    @GroupThreads(1)
    @Benchmark
    public void concurrentTerminate(GroupState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subjects.CompletableSubject subject = io.reactivex.rxjava3.subjects.CompletableSubject.create();
        blackhole.consume(subject);
        if ("complete".equals(state.terminalMode)) {
            subject.onComplete();
        } else {
            subject.onError(state.error);
        }
        blackhole.consume(subject.hasComplete());
        blackhole.consume(subject.hasThrowable());
        blackhole.consume(subject.getThrowable());
        blackhole.consume(subject.hasObservers());
    }
}