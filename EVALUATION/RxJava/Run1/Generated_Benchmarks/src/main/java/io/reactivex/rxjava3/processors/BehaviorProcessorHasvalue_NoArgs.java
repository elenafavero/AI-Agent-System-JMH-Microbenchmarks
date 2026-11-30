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
public class BehaviorProcessorHasvalue_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        public int inputValue;
        public io.reactivex.rxjava3.processors.BehaviorProcessor<java.lang.Integer> processor;

        @Setup
        public void setup() {
            processor = io.reactivex.rxjava3.processors.BehaviorProcessor.create();
            inputValue = 1;
            for (int i = 0; i < itemCount; i++) {
                processor.onNext(inputValue + i);
            }
        }
    }

    @Benchmark
    public void hasValue(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        boolean result = state.processor.hasValue();
        blackhole.consume(result);
    }

    @Benchmark
    @Group("concurrentHasValue")
    @GroupThreads(1)
    public void writer(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        state.inputValue = state.inputValue + 1;
        state.processor.onNext(state.inputValue);
        blackhole.consume(state.inputValue);
        blackhole.consume(state.processor);
    }

    @Benchmark
    @Group("concurrentHasValue")
    @GroupThreads(3)
    public void reader(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        boolean result = state.processor.hasValue();
        blackhole.consume(result);
    }
}