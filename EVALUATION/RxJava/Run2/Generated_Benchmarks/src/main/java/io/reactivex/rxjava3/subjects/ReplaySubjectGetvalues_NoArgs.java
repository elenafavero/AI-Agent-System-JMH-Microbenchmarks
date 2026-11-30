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
public class ReplaySubjectGetvalues_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.subjects.ReplaySubject<java.lang.Integer> subject;
        public int baseValue;

        @Setup
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.ReplaySubject.create();
            baseValue = 7;
            for (int i = 0; i < itemCount; i++) {
                subject.onNext(baseValue + i);
            }
        }
    }

    @Benchmark
    public void getValues(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        java.lang.Object[] values = state.subject.getValues();
        blackhole.consume(values);
        for (java.lang.Object value : values) {
            blackhole.consume(value);
        }
    }

    @Benchmark
    @Group("concurrentGetValues")
    @GroupThreads(1)
    public void concurrentGetValues(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        java.lang.Object[] values = state.subject.getValues();
        blackhole.consume(values);
        for (java.lang.Object value : values) {
            blackhole.consume(value);
        }
    }

    @Benchmark
    @Group("concurrentGetValues")
    @GroupThreads(1)
    public void concurrentProducer(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        state.subject.onNext(state.baseValue);
        blackhole.consume(state.subject);
    }
}