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
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MulticastProcessorCreate_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({ "128", "1024" })
        int itemCount;

        int inputValue;
        java.util.List<java.lang.Integer> values;

        @Setup
        public void setup() {
            inputValue = 777;
            values = new java.util.ArrayList<java.lang.Integer>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                values.add(inputValue + i);
            }
        }
    }

    @State(Scope.Group)
    public static class ConcurrentState {
        @Param({ "128", "1024" })
        int itemCount;

        int inputValue;
        int index;
        io.reactivex.rxjava3.processors.MulticastProcessor<java.lang.Integer> processor;
        io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer> subscriber1;
        io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer> subscriber2;

        @Setup
        public void setup() {
            inputValue = 777;
            index = 0;
            processor = io.reactivex.rxjava3.processors.MulticastProcessor.<java.lang.Integer>create();
            processor.start();
            subscriber1 = new io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer>(0L);
            subscriber2 = new io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer>(0L);
            processor.subscribe(subscriber1);
            processor.subscribe(subscriber2);
            subscriber1.request(itemCount);
            subscriber2.request(itemCount);
        }
    }

    @Benchmark
    public void createAndExecute(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.processors.MulticastProcessor<java.lang.Integer> processor =
                io.reactivex.rxjava3.processors.MulticastProcessor.<java.lang.Integer>create();
        processor.start();
        blackhole.consume(processor);

        io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer> subscriber1 =
                new io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer>(0L);
        io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer> subscriber2 =
                new io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer>(0L);

        blackhole.consume(subscriber1);
        blackhole.consume(subscriber2);

        processor.subscribe(subscriber1);
        processor.subscribe(subscriber2);

        subscriber1.request(state.itemCount);
        subscriber2.request(state.itemCount);

        for (java.lang.Integer value : state.values) {
            blackhole.consume(value);
            processor.onNext(value);
        }
        processor.onComplete();

        subscriber1.awaitDone(1, java.util.concurrent.TimeUnit.MINUTES);
        subscriber2.awaitDone(1, java.util.concurrent.TimeUnit.MINUTES);

        blackhole.consume(subscriber1.values());
        blackhole.consume(subscriber2.values());
        blackhole.consume(subscriber1);
        blackhole.consume(subscriber2);
    }

    @Benchmark
    @Group("multicast")
    @GroupThreads(1)
    public void producer(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int value = state.inputValue + state.index;
        state.index++;
        if (state.index == state.itemCount) {
            state.index = 0;
        }
        blackhole.consume(value);
        state.processor.onNext(java.lang.Integer.valueOf(value));
    }

    @Benchmark
    @Group("multicast")
    @GroupThreads(1)
    public void consumer1(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.subscriber1.request(1L);
        blackhole.consume(state.subscriber1);
        blackhole.consume(state.processor);
    }

    @Benchmark
    @Group("multicast")
    @GroupThreads(1)
    public void consumer2(ConcurrentState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.subscriber2.request(1L);
        blackhole.consume(state.subscriber2);
        blackhole.consume(state.processor);
    }
}