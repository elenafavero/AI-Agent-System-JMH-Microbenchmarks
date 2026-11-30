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
public class FlowableReplay_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int startValue;
        public io.reactivex.rxjava3.core.Flowable<Integer> source;
        public org.reactivestreams.Subscriber<Integer> subscriber;

        @Setup(Level.Trial)
        public void setup() {
            startValue = 1;
            source = io.reactivex.rxjava3.core.Flowable.range(startValue, itemCount);
        }

        @Setup(Level.Invocation)
        public void setupSubscriber(final org.openjdk.jmh.infra.Blackhole blackhole) {
            subscriber = new org.reactivestreams.Subscriber<Integer>() {
                org.reactivestreams.Subscription subscription;

                @Override
                public void onSubscribe(org.reactivestreams.Subscription s) {
                    subscription = s;
                    blackhole.consume(s);
                    s.request(Long.MAX_VALUE);
                }

                @Override
                public void onNext(Integer t) {
                    blackhole.consume(t);
                }

                @Override
                public void onError(Throwable t) {
                    blackhole.consume(t);
                }

                @Override
                public void onComplete() {
                    blackhole.consume(subscription);
                }
            };
        }
    }

    @Benchmark
    public void replay(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.flowables.ConnectableFlowable<Integer> connectable = state.source.replay();
        blackhole.consume(connectable);
        connectable.subscribe(state.subscriber);
        io.reactivex.rxjava3.disposables.Disposable connection = connectable.connect();
        blackhole.consume(connection);
    }
}