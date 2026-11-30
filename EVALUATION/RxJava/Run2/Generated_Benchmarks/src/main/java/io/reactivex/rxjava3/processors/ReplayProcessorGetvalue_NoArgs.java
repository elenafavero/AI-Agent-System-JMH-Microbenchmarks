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
public class ReplayProcessorGetvalue_NoArgs {

    @State(Scope.Thread)
    public static class SingleThreadState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;
        public io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processor;

        @Setup
        public void setup() {
            processor = io.reactivex.rxjava3.processors.ReplayProcessor.create();
            baseValue = 37;
            for (int i = 0; i < itemCount; i++) {
                java.lang.Integer value = java.lang.Integer.valueOf(baseValue + i);
                processor.onNext(value);
            }
        }
    }

    @State(Scope.Group)
    public static class ConcurrentState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;
        public java.util.concurrent.atomic.AtomicInteger nextValue;
        public io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processor;

        @Setup
        public void setup() {
            processor = io.reactivex.rxjava3.processors.ReplayProcessor.create();
            baseValue = 73;
            nextValue = new java.util.concurrent.atomic.AtomicInteger(baseValue + itemCount);
            for (int i = 0; i < itemCount; i++) {
                java.lang.Integer value = java.lang.Integer.valueOf(baseValue + i);
                processor.onNext(value);
            }
        }
    }

    @Benchmark
    public void getValue(org.openjdk.jmh.infra.Blackhole blackhole, SingleThreadState state) {
        java.lang.Integer value = state.processor.getValue();
        blackhole.consume(value);
    }

    @Benchmark
    @Group("concurrentGetValue")
    @GroupThreads(1)
    public void producer(org.openjdk.jmh.infra.Blackhole blackhole, ConcurrentState state) {
        java.lang.Integer value = java.lang.Integer.valueOf(state.nextValue.getAndIncrement());
        blackhole.consume(value);
        state.processor.onNext(value);
    }

    @Benchmark
    @Group("concurrentGetValue")
    @GroupThreads(1)
    public void consumer(org.openjdk.jmh.infra.Blackhole blackhole, ConcurrentState state) {
        java.lang.Integer value = state.processor.getValue();
        blackhole.consume(value);
    }
}