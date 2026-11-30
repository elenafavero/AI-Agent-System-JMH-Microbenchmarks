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
public class MulticastProcessorOffer_WithObject {

    @State(Scope.Thread)
    public static class OfferState {
        @Param({"16", "256"})
        public int bufferSize;

        public Integer value;

        public io.reactivex.rxjava3.processors.MulticastProcessor<Integer> processor;

        @Setup(Level.Iteration)
        public void setup() {
            processor = io.reactivex.rxjava3.processors.MulticastProcessor.create(bufferSize, false);
            processor.start();
            processor.test().requestMore(Long.MAX_VALUE);
            value = Integer.valueOf(bufferSize + 1);
        }
    }

    @State(Scope.Group)
    public static class ConcurrentState {
        @Param({"16", "256"})
        public int bufferSize;

        public Integer value;

        public io.reactivex.rxjava3.processors.MulticastProcessor<Integer> processor;

        public io.reactivex.rxjava3.subscribers.TestSubscriber<Integer> subscriber;

        @Setup(Level.Iteration)
        public void setup() {
            processor = io.reactivex.rxjava3.processors.MulticastProcessor.create(bufferSize, false);
            processor.start();
            subscriber = processor.test(0L);
            subscriber.requestMore(Long.MAX_VALUE);
            value = Integer.valueOf(bufferSize + 1);
        }
    }

    @Benchmark
    public void offer(OfferState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.processors.MulticastProcessor<Integer> processor = state.processor;
        Integer value = state.value;
        blackhole.consume(processor);
        blackhole.consume(value);
        boolean result = processor.offer(value);
        blackhole.consume(result);
    }

    @Benchmark
    @Group("offerConcurrent")
    @GroupThreads(1)
    public void offerConcurrent(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.processors.MulticastProcessor<Integer> processor = state.processor;
        Integer value = state.value;
        blackhole.consume(processor);
        blackhole.consume(value);
        boolean result = processor.offer(value);
        blackhole.consume(result);
    }

    @Benchmark
    @Group("offerConcurrent")
    @GroupThreads(1)
    public void consumeConcurrent(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.subscribers.TestSubscriber<Integer> subscriber = state.subscriber;
        java.util.List<Integer> values = subscriber.values();
        int sizeBefore = values.size();
        Integer consumed = sizeBefore != 0 ? values.get(sizeBefore - 1) : null;
        blackhole.consume(subscriber);
        blackhole.consume(values);
        blackhole.consume(sizeBefore);
        blackhole.consume(consumed);
    }
}