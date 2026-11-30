package io.reactivex.rxjava3.processors;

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
public class ReplayProcessorGetvalues_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;
        public ReplayProcessor<Integer> processor;

        @Setup
        public void setup() {
            baseValue = 37;
            processor = ReplayProcessor.create();
            for (int i = 0; i < itemCount; i++) {
                processor.onNext(baseValue + i);
            }
        }
    }

    @State(Scope.Group)
    public static class GroupBenchmarkState extends BenchmarkState {
    }

    @Benchmark
    public void getValues(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        Object[] values = state.processor.getValues();
        blackhole.consume(values);
        for (Object value : values) {
            blackhole.consume(value);
        }
    }

    @Benchmark
    @Group("concurrentGetValues")
    @GroupThreads(1)
    public void writer(org.openjdk.jmh.infra.Blackhole blackhole, GroupBenchmarkState state) {
        int next = state.baseValue + state.itemCount;
        state.baseValue = next + 1;
        state.processor.onNext(next);
        blackhole.consume(next);
    }

    @Benchmark
    @Group("concurrentGetValues")
    @GroupThreads(3)
    public void reader(org.openjdk.jmh.infra.Blackhole blackhole, GroupBenchmarkState state) {
        Object[] values = state.processor.getValues();
        blackhole.consume(values);
        for (Object value : values) {
            blackhole.consume(value);
        }
    }
}