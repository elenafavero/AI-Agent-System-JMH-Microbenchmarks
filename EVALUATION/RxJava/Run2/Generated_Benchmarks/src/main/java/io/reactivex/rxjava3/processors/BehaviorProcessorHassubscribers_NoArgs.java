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
public class BehaviorProcessorHassubscribers_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"1", "64"})
        public int subscriberCount;

        public io.reactivex.rxjava3.processors.BehaviorProcessor<java.lang.Integer> processor;
        public java.util.List<org.reactivestreams.Subscription> subscriptions;
        public int inputValue;

        @Setup(Level.Trial)
        public void setup() {
            processor = io.reactivex.rxjava3.processors.BehaviorProcessor.create();
            subscriptions = new java.util.ArrayList<org.reactivestreams.Subscription>(subscriberCount);
            inputValue = subscriberCount + 1;

            for (int i = 0; i < subscriberCount; i++) {
                final org.reactivestreams.Subscription[] holder = new org.reactivestreams.Subscription[1];
                processor.subscribe(new org.reactivestreams.Subscriber<java.lang.Integer>() {
                    @Override
                    public void onSubscribe(org.reactivestreams.Subscription s) {
                        holder[0] = s;
                        s.request(Long.MAX_VALUE);
                    }

                    @Override
                    public void onNext(java.lang.Integer t) {
                    }

                    @Override
                    public void onError(java.lang.Throwable t) {
                    }

                    @Override
                    public void onComplete() {
                    }
                });
                subscriptions.add(holder[0]);
            }

            processor.onNext(inputValue);
        }
    }

    @Benchmark
    public void hasSubscribers(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        boolean result = state.processor.hasSubscribers();
        blackhole.consume(result);
        blackhole.consume(state.subscriptions);
    }

    @Benchmark
    @Group("hasSubscribersConcurrent")
    @GroupThreads(1)
    public void hasSubscribersConcurrent(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        boolean result = state.processor.hasSubscribers();
        blackhole.consume(result);
    }

    @Benchmark
    @Group("hasSubscribersConcurrent")
    @GroupThreads(1)
    public void emitConcurrent(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        state.processor.onNext(state.inputValue);
        blackhole.consume(state.inputValue);
    }
}