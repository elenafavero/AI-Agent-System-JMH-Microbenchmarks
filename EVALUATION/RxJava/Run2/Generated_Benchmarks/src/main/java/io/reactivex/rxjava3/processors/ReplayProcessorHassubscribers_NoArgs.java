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
public class ReplayProcessorHassubscribers_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int value;

        public io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processorWithSubscribers;
        public io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processorWithoutSubscribers;
        public io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer>[] subscribers;

        @Setup
        public void setup() {
            processorWithSubscribers = io.reactivex.rxjava3.processors.ReplayProcessor.create();
            processorWithoutSubscribers = io.reactivex.rxjava3.processors.ReplayProcessor.create();
            subscribers = new io.reactivex.rxjava3.subscribers.TestSubscriber[itemCount];
            value = itemCount;

            for (int i = 0; i < itemCount; i++) {
                processorWithSubscribers.onNext(value + i);
                io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer> subscriber = new io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer>(0L);
                subscribers[i] = subscriber;
                processorWithSubscribers.subscribe(subscriber);
                subscriber.request(java.lang.Long.MAX_VALUE);
            }

            for (int i = 0; i < itemCount; i++) {
                processorWithoutSubscribers.onNext(value + i);
            }
        }
    }

    @State(Scope.Group)
    public static class ConcurrentState {
        @Param({"10", "1000"})
        public int itemCount;

        public int value;
        public int index;
        public io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processor;
        public io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer>[] subscribers;

        @Setup(org.openjdk.jmh.annotations.Level.Iteration)
        public void setup() {
            processor = io.reactivex.rxjava3.processors.ReplayProcessor.create();
            subscribers = new io.reactivex.rxjava3.subscribers.TestSubscriber[itemCount];
            value = itemCount;
            index = 0;

            for (int i = 0; i < itemCount; i++) {
                processor.onNext(value + i);
                io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer> subscriber = new io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer>(0L);
                subscribers[i] = subscriber;
            }

            io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer> initialSubscriber = subscribers[0];
            processor.subscribe(initialSubscriber);
            initialSubscriber.request(java.lang.Long.MAX_VALUE);
            index = 1 % itemCount;
        }
    }

    @Benchmark
    public void hasSubscribersTrue(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.processorWithSubscribers.hasSubscribers();
        blackhole.consume(result);
        blackhole.consume(state.processorWithSubscribers);
        blackhole.consume(state.subscribers);
    }

    @Benchmark
    public void hasSubscribersFalse(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.processorWithoutSubscribers.hasSubscribers();
        blackhole.consume(result);
        blackhole.consume(state.processorWithoutSubscribers);
    }

    @Benchmark
    @Group("hasSubscribersConcurrent")
    @GroupThreads(1)
    public void concurrentReader(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.processor.hasSubscribers();
        blackhole.consume(result);
        blackhole.consume(state.processor);
        blackhole.consume(state.index);
    }

    @Benchmark
    @Group("hasSubscribersConcurrent")
    @GroupThreads(1)
    public void concurrentSubscriber(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int idx = state.index;
        io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer> subscriber = state.subscribers[idx];
        subscriber.cancel();
        state.processor.subscribe(subscriber);
        subscriber.request(java.lang.Long.MAX_VALUE);
        state.index = idx + 1 == state.itemCount ? 0 : idx + 1;
        blackhole.consume(subscriber);
        blackhole.consume(state.processor);
        blackhole.consume(state.index);
    }
}