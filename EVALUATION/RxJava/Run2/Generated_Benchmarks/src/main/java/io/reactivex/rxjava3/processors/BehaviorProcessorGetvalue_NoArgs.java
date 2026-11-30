package io.reactivex.rxjava3.processors;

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
public class BehaviorProcessorGetvalue_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.processors.BehaviorProcessor<java.lang.Integer> processor;
        public int inputValue;

        @Setup(Level.Iteration)
        public void setup() {
            processor = io.reactivex.rxjava3.processors.BehaviorProcessor.create();
            inputValue = itemCount;
            for (int i = 0; i < itemCount; i++) {
                processor.onNext(inputValue + i);
            }
        }
    }

    @Benchmark
    public void getValue(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer value = state.processor.getValue();
        blackhole.consume(value);
    }

    @Benchmark
    @Group("concurrent")
    @GroupThreads(1)
    public void writer(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int value = state.inputValue++;
        blackhole.consume(value);
        state.processor.onNext(value);
    }

    @Benchmark
    @Group("concurrent")
    @GroupThreads(3)
    public void reader(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer value = state.processor.getValue();
        blackhole.consume(value);
    }
}