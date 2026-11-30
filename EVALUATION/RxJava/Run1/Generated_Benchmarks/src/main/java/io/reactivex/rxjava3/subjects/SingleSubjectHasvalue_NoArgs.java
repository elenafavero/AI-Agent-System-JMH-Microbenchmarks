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
public class SingleSubjectHasvalue_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"1", "1024"})
        public int valueSeed;

        @Param({"pending", "success", "error"})
        public java.lang.String stateKind;

        public io.reactivex.rxjava3.subjects.SingleSubject<java.lang.Integer> subject;
        public int value;

        @Setup
        public void setup() {
            io.reactivex.rxjava3.subjects.SingleSubject<java.lang.Integer> localSubject =
                    io.reactivex.rxjava3.subjects.SingleSubject.create();
            int localValue = valueSeed;

            if ("success".equals(stateKind)) {
                localSubject.onSuccess(java.lang.Integer.valueOf(localValue));
            } else if ("error".equals(stateKind)) {
                localSubject.onError(new java.lang.IllegalStateException("benchmark-" + localValue));
            }

            subject = localSubject;
            value = localValue;
        }
    }

    @State(Scope.Group)
    public static class GroupState {
        @Param({"1", "1024"})
        public int valueSeed;

        public io.reactivex.rxjava3.subjects.SingleSubject<java.lang.Integer> subject;
        public int value;

        @Setup
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.SingleSubject.create();
            value = valueSeed;
        }
    }

    @Benchmark
    public void hasValue(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.value);
        blackhole.consume(state.subject);
        blackhole.consume(state.subject.hasValue());
    }

    @Benchmark
    @Group("concurrentHasValueAfterSuccess")
    @GroupThreads(1)
    public void signalSuccess(GroupState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.value);
        blackhole.consume(state.subject);
        state.subject.onSuccess(java.lang.Integer.valueOf(state.value));
        blackhole.consume(state.subject.hasValue());
    }

    @Benchmark
    @Group("concurrentHasValueAfterSuccess")
    @GroupThreads(3)
    public void concurrentHasValue(GroupState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.value);
        blackhole.consume(state.subject);
        blackhole.consume(state.subject.hasValue());
    }
}