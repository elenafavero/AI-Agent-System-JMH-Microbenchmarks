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
import org.openjdk.jmh.annotations.Threads;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
public class ReplayProcessorGetvalue_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;
        public io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processor;
        public volatile int producerValue;

        @Setup
        public void setup() {
            baseValue = 123;
            producerValue = baseValue + itemCount;
            processor = io.reactivex.rxjava3.processors.ReplayProcessor.create();
            for (int i = 0; i < itemCount; i++) {
                java.lang.Integer value = java.lang.Integer.valueOf(baseValue + i);
                processor.onNext(value);
            }
        }
    }

    @Benchmark
    @Threads(1)
    public void getValue(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer value = state.processor.getValue();
        blackhole.consume(value);
    }

    @Benchmark
    @Group("concurrentGetValue")
    @GroupThreads(1)
    public void producer(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int next = state.producerValue + 1;
        state.producerValue = next;
        java.lang.Integer value = java.lang.Integer.valueOf(next);
        blackhole.consume(value);
        state.processor.onNext(value);
    }

    @Benchmark
    @Group("concurrentGetValue")
    @GroupThreads(1)
    public void consumer(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer value = state.processor.getValue();
        blackhole.consume(value);
    }
}