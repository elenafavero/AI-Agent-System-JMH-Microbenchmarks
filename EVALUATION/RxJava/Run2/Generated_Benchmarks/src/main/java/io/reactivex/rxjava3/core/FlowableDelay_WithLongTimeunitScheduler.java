package io.reactivex.rxjava3.core;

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
public class FlowableDelay_WithLongTimeunitScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int itemCount;

        @Param({"1", "2"})
        public long delayTime;

        public java.util.concurrent.TimeUnit timeUnit;
        public java.util.List<java.lang.Integer> items;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public int expectedSum;
        public io.reactivex.rxjava3.core.Scheduler scheduler;

        @Setup(Level.Trial)
        public void setup() {
            timeUnit = java.util.concurrent.TimeUnit.MILLISECONDS;
            items = new java.util.ArrayList<java.lang.Integer>(itemCount);
            int sum = 0;
            for (int i = 0; i < itemCount; i++) {
                int value = i + 1;
                items.add(java.lang.Integer.valueOf(value));
                sum += value;
            }
            expectedSum = sum;
            source = io.reactivex.rxjava3.core.Flowable.fromIterable(items);
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.single();
        }
    }

    @Benchmark
    public int delay(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> delayed =
            state.source.delay(state.delayTime, state.timeUnit, state.scheduler);

        blackhole.consume(delayed);
        blackhole.consume(state.scheduler);

        java.util.List<java.lang.Integer> values = delayed.toList().blockingGet();

        blackhole.consume(values);

        int deliveredCount = values.size();
        int deliveredSum = 0;

        for (java.lang.Integer v : values) {
            blackhole.consume(v);
            int value = v.intValue();
            deliveredSum += value;
            blackhole.consume(value);
        }

        if (deliveredCount != state.itemCount) {
            throw new java.lang.IllegalStateException("Expected item count " + state.itemCount + " but got " + deliveredCount);
        }

        if (deliveredSum != state.expectedSum) {
            throw new java.lang.IllegalStateException("Expected sum " + state.expectedSum + " but got " + deliveredSum);
        }

        blackhole.consume(deliveredCount);
        blackhole.consume(deliveredSum);
        blackhole.consume(state.expectedSum);

        return deliveredSum;
    }
}