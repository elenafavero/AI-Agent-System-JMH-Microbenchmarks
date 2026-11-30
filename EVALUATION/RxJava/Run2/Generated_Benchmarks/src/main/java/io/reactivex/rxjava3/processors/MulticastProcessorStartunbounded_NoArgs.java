package io.reactivex.rxjava3.processors;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MulticastProcessorStartunbounded_NoArgs {

    @Param({"16", "256", "1024"})
    int bufferSize;

    @Param({"1", "100", "10000"})
    int itemCount;

    int inputValue;
    Integer[] values;
    long expectedSum;

    @Setup(Level.Trial)
    public void setup() {
        inputValue = 1;
    }

    @Setup(Level.Iteration)
    public void prepareValues() {
        Integer[] localValues = new Integer[itemCount];
        int base = inputValue + bufferSize;
        long sum = 0L;
        for (int i = 0; i < itemCount; i++) {
            Integer v = Integer.valueOf(base + i);
            localValues[i] = v;
            sum += v.intValue();
        }
        values = localValues;
        expectedSum = sum;
    }

    @Benchmark
    public void startUnbounded(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.processors.MulticastProcessor<Integer> processor =
                io.reactivex.rxjava3.processors.MulticastProcessor.create(bufferSize);
        RecordingSubscriber subscriber = new RecordingSubscriber();

        processor.subscribe(subscriber);
        processor.startUnbounded();

        Integer[] localValues = values;
        for (int i = 0; i < localValues.length; i++) {
            Integer next = localValues[i];
            blackhole.consume(next);
            processor.onNext(next);
        }
        processor.onComplete();

        blackhole.consume(processor);
        blackhole.consume(subscriber);
        blackhole.consume(subscriber.sum);
        blackhole.consume(subscriber.count);
        blackhole.consume(subscriber.completed);
        blackhole.consume(subscriber.error);
        blackhole.consume(subscriber.count == localValues.length);
        blackhole.consume(subscriber.sum == expectedSum);
        blackhole.consume(subscriber.completed && subscriber.error == null);
        blackhole.consume(processor.hasComplete());
        blackhole.consume(!processor.hasSubscribers());
    }

    @State(Scope.Group)
    public static class GroupState {
        @Param({"16", "256", "1024"})
        int bufferSize;

        @Param({"100", "10000"})
        int itemCount;

        volatile int inputValue;
        volatile Integer[] values;
        volatile long expectedSum;

        @Setup(Level.Iteration)
        public void setup() {
            inputValue = 1;
            Integer[] localValues = new Integer[itemCount];
            int base = inputValue + bufferSize;
            long sum = 0L;
            for (int i = 0; i < itemCount; i++) {
                Integer v = Integer.valueOf(base + i);
                localValues[i] = v;
                sum += v.intValue();
            }
            values = localValues;
            expectedSum = sum;
        }
    }

    @State(Scope.Thread)
    public static class ProducerState {
        io.reactivex.rxjava3.processors.MulticastProcessor<Integer> processor;
        RecordingSubscriber subscriber;
        Integer[] values;
        long expectedSum;

        @Setup(Level.Invocation)
        public void setup(GroupState state) {
            io.reactivex.rxjava3.processors.MulticastProcessor<Integer> p =
                    io.reactivex.rxjava3.processors.MulticastProcessor.create(state.bufferSize);
            RecordingSubscriber s = new RecordingSubscriber();
            p.subscribe(s);
            values = state.values;
            expectedSum = state.expectedSum;
            processor = p;
            subscriber = s;
        }
    }

    @Group("concurrentStartUnbounded")
    @GroupThreads(1)
    @Benchmark
    public void concurrentProducer(ProducerState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.processors.MulticastProcessor<Integer> processor = state.processor;
        RecordingSubscriber subscriber = state.subscriber;

        processor.startUnbounded();

        Integer[] localValues = state.values;
        for (int i = 0; i < localValues.length; i++) {
            Integer next = localValues[i];
            blackhole.consume(next);
            processor.onNext(next);
        }
        processor.onComplete();

        blackhole.consume(processor);
        blackhole.consume(subscriber);
        blackhole.consume(subscriber.sum);
        blackhole.consume(subscriber.count);
        blackhole.consume(subscriber.completed);
        blackhole.consume(subscriber.error);
        blackhole.consume(subscriber.count == localValues.length);
        blackhole.consume(subscriber.sum == state.expectedSum);
        blackhole.consume(subscriber.completed && subscriber.error == null);
        blackhole.consume(processor.hasComplete());
    }

    @Group("concurrentStartUnbounded")
    @GroupThreads(1)
    @Benchmark
    public void concurrentObserver(ProducerState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        RecordingSubscriber subscriber = state.subscriber;
        blackhole.consume(subscriber);
        blackhole.consume(subscriber.sum);
        blackhole.consume(subscriber.count);
        blackhole.consume(subscriber.completed);
        blackhole.consume(subscriber.error);
        blackhole.consume(state.processor);
    }

    static final class RecordingSubscriber extends io.reactivex.rxjava3.subscribers.DisposableSubscriber<Integer> {
        volatile long sum;
        volatile int count;
        volatile boolean completed;
        volatile Throwable error;

        @Override
        public void onNext(Integer t) {
            sum += t.intValue();
            count++;
        }

        @Override
        public void onError(Throwable t) {
            error = t;
        }

        @Override
        public void onComplete() {
            completed = true;
        }
    }
}