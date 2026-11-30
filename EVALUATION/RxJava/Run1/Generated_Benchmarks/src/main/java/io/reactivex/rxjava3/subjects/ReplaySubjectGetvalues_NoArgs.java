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
public class ReplaySubjectGetvalues_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.subjects.ReplaySubject<java.lang.Integer> subject;
        public int valueSeed;

        @Setup(Level.Iteration)
        public void setup() {
            subject = io.reactivex.rxjava3.subjects.ReplaySubject.create();
            valueSeed = 1;
            for (int i = 0; i < itemCount; i++) {
                subject.onNext(valueSeed + i);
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
    @GroupThreads(3)
    public void getValuesConcurrent(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        java.lang.Object[] values = state.subject.getValues();
        blackhole.consume(values);
        for (java.lang.Object value : values) {
            blackhole.consume(value);
        }
    }

    @Benchmark
    @Group("concurrentGetValues")
    @GroupThreads(1)
    public void writer(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        int next = ++state.valueSeed;
        state.subject.onNext(next);
        blackhole.consume(next);
    }
}