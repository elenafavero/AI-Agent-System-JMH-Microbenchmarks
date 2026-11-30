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
public class PublishSubjectHascomplete_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.subjects.PublishSubject<Integer> subject;
        public int value;

        @Setup
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.PublishSubject.create();
            value = itemCount;
            for (int i = 0; i < itemCount; i++) {
                subject.subscribe();
            }
        }
    }

    @State(Scope.Group)
    public static class GroupState {
        public io.reactivex.rxjava3.subjects.PublishSubject<Integer> subject;
        public int value;

        @Setup
        public void setup(BenchmarkState benchmarkState) {
            subject = io.reactivex.rxjava3.subjects.PublishSubject.create();
            value = benchmarkState.itemCount;
            for (int i = 0; i < benchmarkState.itemCount; i++) {
                subject.subscribe();
            }
        }
    }

    @Benchmark
    public void hasComplete(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        blackhole.consume(state.subject);
        blackhole.consume(state.subject.hasComplete());
    }

    @Benchmark
    @Group("concurrentHasComplete")
    @GroupThreads(3)
    public void concurrentHasComplete(org.openjdk.jmh.infra.Blackhole blackhole, GroupState state) {
        blackhole.consume(state.subject);
        blackhole.consume(state.subject.hasComplete());
    }

    @Benchmark
    @Group("concurrentHasComplete")
    @GroupThreads(1)
    public void concurrentComplete(org.openjdk.jmh.infra.Blackhole blackhole, GroupState state) {
        blackhole.consume(state.value);
        state.subject.onNext(state.value);
        state.subject.onComplete();
        blackhole.consume(state.subject);
    }
}