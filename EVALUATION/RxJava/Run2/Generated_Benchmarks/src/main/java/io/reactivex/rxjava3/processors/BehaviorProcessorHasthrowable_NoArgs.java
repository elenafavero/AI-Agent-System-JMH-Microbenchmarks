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
public class BehaviorProcessorHasthrowable_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int value;

        public io.reactivex.rxjava3.processors.BehaviorProcessor<java.lang.Integer> processor;

        @Setup
        public void setup() {
            processor = io.reactivex.rxjava3.processors.BehaviorProcessor.create();
            value = itemCount;
            for (int i = 0; i < itemCount; i++) {
                processor.onNext(value + i);
            }
        }
    }

    @State(Scope.Group)
    public static class GroupState {
        @Param({"10", "1000"})
        public int itemCount;

        public int value;

        public io.reactivex.rxjava3.processors.BehaviorProcessor<java.lang.Integer> processor;

        @Setup
        public void setup() {
            processor = io.reactivex.rxjava3.processors.BehaviorProcessor.create();
            value = itemCount;
            for (int i = 0; i < itemCount; i++) {
                processor.onNext(value + i);
            }
        }
    }

    @Benchmark
    public void hasThrowable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.processor.hasThrowable();
        blackhole.consume(result);
        blackhole.consume(state.processor);
    }

    @Benchmark
    @Group("concurrentHasThrowable")
    @GroupThreads(1)
    public void readHasThrowable(GroupState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.processor.hasThrowable();
        blackhole.consume(result);
        blackhole.consume(state.processor);
    }

    @Benchmark
    @Group("concurrentHasThrowable")
    @GroupThreads(1)
    public void writeSignals(GroupState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int next = state.value++;
        blackhole.consume(next);
        state.processor.onNext(next);
        blackhole.consume(state.processor);
    }
}