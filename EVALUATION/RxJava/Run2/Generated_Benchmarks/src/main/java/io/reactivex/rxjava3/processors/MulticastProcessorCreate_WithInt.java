package io.reactivex.rxjava3.processors;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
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
public class MulticastProcessorCreate_WithInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "256", "1024"})
        public int bufferSize;

        @Param({"1024", "4096", "16384"})
        public int itemCount;

        public int[] values;

        @Setup(Level.Trial)
        public void setup() {
            values = new int[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + bufferSize;
            }
        }
    }

    @Benchmark
    public void createAndExecute(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.processors.MulticastProcessor<java.lang.Integer> processor =
                io.reactivex.rxjava3.processors.MulticastProcessor.create(state.bufferSize);
        processor.start();
        blackhole.consume(processor);

        io.reactivex.rxjava3.subscribers.DisposableSubscriber<java.lang.Integer> subscriber =
                new io.reactivex.rxjava3.subscribers.DisposableSubscriber<java.lang.Integer>() {
                    @Override
                    public void onNext(java.lang.Integer t) {
                        blackhole.consume(t);
                    }

                    @Override
                    public void onError(java.lang.Throwable t) {
                        blackhole.consume(t);
                    }

                    @Override
                    public void onComplete() {
                        blackhole.consume(this);
                    }
                };

        blackhole.consume(subscriber);
        processor.subscribe(subscriber);

        int[] values = state.values;
        for (int i = 0; i < values.length; i++) {
            java.lang.Integer item = java.lang.Integer.valueOf(values[i]);
            blackhole.consume(item);
            processor.onNext(item);
        }

        processor.onComplete();
        blackhole.consume(processor.hasComplete());
        blackhole.consume(processor.hasThrowable());
        blackhole.consume(processor.hasSubscribers());
        subscriber.dispose();
        blackhole.consume(subscriber);
    }
}