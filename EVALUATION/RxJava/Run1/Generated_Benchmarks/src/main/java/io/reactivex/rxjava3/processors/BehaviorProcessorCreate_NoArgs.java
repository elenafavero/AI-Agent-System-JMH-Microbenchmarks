package io.reactivex.rxjava3.processors;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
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
public class BehaviorProcessorCreate_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @org.openjdk.jmh.annotations.Param({ "1", "128", "1024" })
        public int itemCount;

        public int startValue;
        public java.lang.Integer[] values;

        @Setup
        public void setup() {
            this.startValue = java.util.concurrent.ThreadLocalRandom.current().nextInt(1, 1024);
            this.values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                this.values[i] = java.lang.Integer.valueOf(startValue + i);
            }
        }
    }

    @Benchmark
    public void createAndExecute(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.processors.BehaviorProcessor<java.lang.Integer> processor =
                io.reactivex.rxjava3.processors.BehaviorProcessor.create();

        io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer> subscriber =
                new io.reactivex.rxjava3.subscribers.TestSubscriber<java.lang.Integer>(state.itemCount);

        processor.subscribe(subscriber);
        blackhole.consume(processor);
        blackhole.consume(subscriber);
        blackhole.consume(processor.hasSubscribers());

        for (int i = 0; i < state.itemCount; i++) {
            java.lang.Integer value = state.values[i];
            blackhole.consume(value);
            processor.onNext(value);
        }

        processor.onComplete();

        subscriber.assertComplete();
        subscriber.assertNoErrors();
        subscriber.assertValueCount(state.itemCount);

        blackhole.consume(processor.hasComplete());
        blackhole.consume(processor.hasThrowable());
        blackhole.consume(processor.getThrowable());
        blackhole.consume(subscriber.values());
    }
}