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
public class BehaviorProcessorOffer_WithObject {

    @State(Scope.Thread)
    public static class OfferState {
        @Param({"10", "100"})
        public int subscriberCount;

        public io.reactivex.rxjava3.processors.BehaviorProcessor<java.lang.Object> processor;
        public java.lang.Object value;
        public java.util.List<org.reactivestreams.Subscriber<java.lang.Object>> subscribers;

        @Setup
        public void setup() {
            processor = io.reactivex.rxjava3.processors.BehaviorProcessor.create();
            value = java.lang.Integer.valueOf(subscriberCount);
            subscribers = new java.util.ArrayList<>(subscriberCount);
            for (int i = 0; i < subscriberCount; i++) {
                org.reactivestreams.Subscriber<java.lang.Object> subscriber =
                        new io.reactivex.rxjava3.subscribers.DefaultSubscriber<java.lang.Object>() {
                            @Override
                            protected void onStart() {
                                request(java.lang.Long.MAX_VALUE);
                            }

                            @Override
                            public void onNext(java.lang.Object t) {
                            }

                            @Override
                            public void onError(java.lang.Throwable t) {
                            }

                            @Override
                            public void onComplete() {
                            }
                        };
                subscribers.add(subscriber);
                processor.subscribe(subscriber);
            }
        }
    }

    @State(Scope.Group)
    public static class ConcurrentState {
        @Param({"10", "100"})
        public int subscriberCount;

        public io.reactivex.rxjava3.processors.BehaviorProcessor<java.lang.Object> processor;
        public java.lang.Object value;
        public java.util.List<org.reactivestreams.Subscriber<java.lang.Object>> subscribers;

        @Setup
        public void setup() {
            processor = io.reactivex.rxjava3.processors.BehaviorProcessor.create();
            value = java.lang.Integer.valueOf(subscriberCount);
            subscribers = new java.util.ArrayList<>(subscriberCount);
            for (int i = 0; i < subscriberCount; i++) {
                org.reactivestreams.Subscriber<java.lang.Object> subscriber =
                        new io.reactivex.rxjava3.subscribers.DefaultSubscriber<java.lang.Object>() {
                            @Override
                            protected void onStart() {
                                request(java.lang.Long.MAX_VALUE);
                            }

                            @Override
                            public void onNext(java.lang.Object t) {
                            }

                            @Override
                            public void onError(java.lang.Throwable t) {
                            }

                            @Override
                            public void onComplete() {
                            }
                        };
                subscribers.add(subscriber);
                processor.subscribe(subscriber);
            }
        }
    }

    @Benchmark
    public void offer(OfferState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Object localValue = state.value;
        boolean result = state.processor.offer(localValue);
        blackhole.consume(localValue);
        blackhole.consume(result);
        blackhole.consume(state.processor);
        blackhole.consume(state.subscribers);
    }

    @Benchmark
    @Group("offerConcurrent")
    @GroupThreads(2)
    public void offerConcurrent(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Object localValue = state.value;
        boolean result = state.processor.offer(localValue);
        blackhole.consume(localValue);
        blackhole.consume(result);
        blackhole.consume(state.processor);
        blackhole.consume(state.subscribers);
    }
}