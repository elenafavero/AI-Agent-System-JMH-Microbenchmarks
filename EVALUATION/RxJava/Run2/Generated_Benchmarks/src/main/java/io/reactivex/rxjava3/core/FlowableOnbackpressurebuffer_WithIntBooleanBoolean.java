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
public class FlowableOnbackpressurebuffer_WithIntBooleanBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        @Param({"16", "128"})
        public int capacity;

        @Param({"true", "false"})
        public boolean delayError;

        @Param({"true", "false"})
        public boolean unbounded;

        @Param({"1", "8", "64"})
        public int requestBatch;

        public java.lang.Integer[] items;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;

        @Setup(Level.Trial)
        public void setup() {
            items = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                items[i] = i + 1;
            }
            source = io.reactivex.rxjava3.core.Flowable.fromArray(items).hide();
        }
    }

    static final class RequestingSubscriber extends io.reactivex.rxjava3.subscribers.DefaultSubscriber<java.lang.Integer> {
        final org.openjdk.jmh.infra.Blackhole blackhole;
        final int batchSize;
        int remaining;
        int consumed;

        RequestingSubscriber(org.openjdk.jmh.infra.Blackhole blackhole, int batchSize) {
            this.blackhole = blackhole;
            this.batchSize = batchSize;
            this.remaining = batchSize;
        }

        @Override
        protected void onStart() {
            request(batchSize);
        }

        @Override
        public void onNext(java.lang.Integer t) {
            blackhole.consume(t);
            consumed++;
            remaining--;
            if (remaining == 0) {
                remaining = batchSize;
                request(batchSize);
            }
        }

        @Override
        public void onError(java.lang.Throwable t) {
            throw new RuntimeException(t);
        }

        @Override
        public void onComplete() {
            blackhole.consume(consumed);
        }
    }

    @Benchmark
    public void onBackpressureBuffer(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> buffered =
            state.source.onBackpressureBuffer(state.capacity, state.delayError, state.unbounded);
        blackhole.consume(buffered);

        RequestingSubscriber subscriber = new RequestingSubscriber(blackhole, state.requestBatch);
        blackhole.consume(subscriber);

        buffered.subscribe(subscriber);
    }
}