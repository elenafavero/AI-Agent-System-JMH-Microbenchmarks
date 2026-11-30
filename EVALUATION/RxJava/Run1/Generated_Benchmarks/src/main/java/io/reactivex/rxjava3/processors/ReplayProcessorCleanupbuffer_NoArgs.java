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
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class ReplayProcessorCleanupbuffer_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "1024"})
        public int itemCount;

        @Param({"8", "64"})
        public int maxSize;

        public io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer>[] processors;
        public int processorIndex;
        public int[] baseValues;

        @Setup(Level.Iteration)
        public void setup() {
            int processorCount = 32;
            processors = (io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer>[])new io.reactivex.rxjava3.processors.ReplayProcessor[processorCount];
            baseValues = new int[processorCount];
            processorIndex = 0;

            for (int i = 0; i < processorCount; i++) {
                io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processor =
                        io.reactivex.rxjava3.processors.ReplayProcessor.createWithSize(maxSize);
                int baseValue = (i + 1) * (itemCount + maxSize + 1);
                baseValues[i] = baseValue;
                for (int j = 0; j < itemCount; j++) {
                    processor.onNext(java.lang.Integer.valueOf(baseValue + j));
                }
                processors[i] = processor;
            }
        }

        public io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> nextProcessor() {
            int idx = processorIndex;
            io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processor = processors[idx];
            idx++;
            if (idx == processors.length) {
                idx = 0;
            }
            processorIndex = idx;
            return processor;
        }
    }

    @State(Scope.Group)
    public static class GroupState {
        @Param({"16", "1024"})
        public int itemCount;

        @Param({"8", "64"})
        public int maxSize;

        public io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processor;
        public int nextValue;

        @Setup(Level.Iteration)
        public void setup() {
            processor = io.reactivex.rxjava3.processors.ReplayProcessor.createWithSize(maxSize);
            nextValue = itemCount + maxSize + 1;
            for (int i = 0; i < itemCount; i++) {
                processor.onNext(java.lang.Integer.valueOf(nextValue));
                nextValue++;
            }
        }
    }

    @Benchmark
    public void cleanupBuffer(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processor = state.nextProcessor();
        blackhole.consume(processor);
        processor.cleanupBuffer();
        blackhole.consume(processor.getValue());
        blackhole.consume(processor.getValues());
        blackhole.consume(processor.hasValue());
        blackhole.consume(processor.hasSubscribers());
    }

    @Group("concurrentCleanup")
    @GroupThreads(1)
    @Benchmark
    public void producer(GroupState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processor = state.processor;
        int next = state.nextValue;
        state.nextValue = next + 1;
        java.lang.Integer value = java.lang.Integer.valueOf(next);
        processor.onNext(value);
        blackhole.consume(processor);
        blackhole.consume(value);
    }

    @Group("concurrentCleanup")
    @GroupThreads(1)
    @Benchmark
    public void cleanupOnly(GroupState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processor = state.processor;
        blackhole.consume(processor);
        processor.cleanupBuffer();
        blackhole.consume(processor.getValue());
        blackhole.consume(processor.hasValue());
        blackhole.consume(processor.hasSubscribers());
    }
}