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
public class AsyncProcessorHasvalue_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.processors.AsyncProcessor<Integer> processor;
        public int baseValue;
        public int completedValue;
        public int nextValue;

        @Setup(Level.Iteration)
        public void setUp() {
            baseValue = 17;
            completedValue = baseValue;
            nextValue = baseValue + itemCount;
            processor = io.reactivex.rxjava3.processors.AsyncProcessor.create();
            for (int i = 0; i < itemCount; i++) {
                processor.onNext(baseValue + i);
            }
            processor.onComplete();
        }
    }

    @Benchmark
    public void hasValue(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        boolean result = state.processor.hasValue();
        blackhole.consume(result);
        blackhole.consume(state.processor);
        blackhole.consume(state.completedValue);
    }

    @Benchmark
    @Group("concurrentHasValue")
    @GroupThreads(3)
    public void concurrentHasValue(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        boolean result = state.processor.hasValue();
        blackhole.consume(result);
        blackhole.consume(state.processor);
        blackhole.consume(state.completedValue);
    }

    @Benchmark
    @Group("concurrentHasValue")
    @GroupThreads(1)
    public void concurrentLateSubscriber(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.subscribers.TestSubscriber<Integer> subscriber = new io.reactivex.rxjava3.subscribers.TestSubscriber<>();
        state.processor.subscribe(subscriber);
        blackhole.consume(subscriber);
        blackhole.consume(state.processor);
        blackhole.consume(state.nextValue);
    }
}