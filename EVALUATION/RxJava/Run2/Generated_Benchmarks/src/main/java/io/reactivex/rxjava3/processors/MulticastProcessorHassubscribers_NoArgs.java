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
public class MulticastProcessorHassubscribers_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int subscriberCount;

        public int prefetch;
        public boolean refCount;
        public int initialRequest;

        public io.reactivex.rxjava3.processors.MulticastProcessor<java.lang.Integer> processorWithSubscribers;
        public io.reactivex.rxjava3.processors.MulticastProcessor<java.lang.Integer> processorWithoutSubscribers;
        public org.reactivestreams.Subscriber<java.lang.Integer>[] subscribers;

        @Setup
        public void setup() {
            prefetch = subscriberCount + 16;
            refCount = false;
            initialRequest = subscriberCount + 1;

            processorWithSubscribers = io.reactivex.rxjava3.processors.MulticastProcessor.create(prefetch, refCount);
            processorWithoutSubscribers = io.reactivex.rxjava3.processors.MulticastProcessor.create(prefetch, refCount);
            subscribers = new org.reactivestreams.Subscriber[subscriberCount];

            for (int i = 0; i < subscriberCount; i++) {
                io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer> subscriber =
                        new io.reactivex.rxjava3.subscribers.TestSubscriber<>(initialRequest);
                subscribers[i] = subscriber;
                processorWithSubscribers.subscribe(subscriber);
            }
        }
    }

    @State(Scope.Group)
    public static class GroupState {
        @Param({"10", "1000"})
        public int subscriberCount;

        public int prefetch;
        public boolean refCount;
        public int initialRequest;
        public io.reactivex.rxjava3.processors.MulticastProcessor<java.lang.Integer> processor;
        public org.reactivestreams.Subscriber<java.lang.Integer>[] subscribers;

        @Setup
        public void setup() {
            prefetch = subscriberCount + 16;
            refCount = false;
            initialRequest = subscriberCount + 1;

            processor = io.reactivex.rxjava3.processors.MulticastProcessor.create(prefetch, refCount);
            subscribers = new org.reactivestreams.Subscriber[subscriberCount];

            for (int i = 0; i < subscriberCount; i++) {
                io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer> subscriber =
                        new io.reactivex.rxjava3.subscribers.TestSubscriber<>(initialRequest);
                subscribers[i] = subscriber;
                processor.subscribe(subscriber);
            }
        }
    }

    @Benchmark
    public void hasSubscribersWithSubscribers(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.reactivestreams.Subscriber<java.lang.Integer>[] localSubscribers = state.subscribers;
        io.reactivex.rxjava3.processors.MulticastProcessor<java.lang.Integer> localProcessor = state.processorWithSubscribers;
        blackhole.consume(localSubscribers);
        blackhole.consume(localProcessor);
        boolean result = localProcessor.hasSubscribers();
        blackhole.consume(result);
    }

    @Benchmark
    public void hasSubscribersWithoutSubscribers(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.processors.MulticastProcessor<java.lang.Integer> localProcessor = state.processorWithoutSubscribers;
        blackhole.consume(localProcessor);
        boolean result = localProcessor.hasSubscribers();
        blackhole.consume(result);
    }

    @Group("hasSubscribersConcurrent")
    @GroupThreads(1)
    @Benchmark
    public void groupHasSubscribers(GroupState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.reactivestreams.Subscriber<java.lang.Integer>[] localSubscribers = state.subscribers;
        io.reactivex.rxjava3.processors.MulticastProcessor<java.lang.Integer> localProcessor = state.processor;
        blackhole.consume(localSubscribers);
        blackhole.consume(localProcessor);
        boolean result = localProcessor.hasSubscribers();
        blackhole.consume(result);
    }
}