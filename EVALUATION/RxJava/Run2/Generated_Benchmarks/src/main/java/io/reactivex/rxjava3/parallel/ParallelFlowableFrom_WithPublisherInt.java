package io.reactivex.rxjava3.parallel;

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
public class ParallelFlowableFrom_WithPublisherInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"2", "4"})
        public int parallelism;

        public org.reactivestreams.Publisher<Integer> source;
        public Integer[] values;

        @Setup(Level.Trial)
        public void setup() {
            values = new Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }
            source = io.reactivex.rxjava3.core.Flowable.fromArray(values);
        }
    }

    @Benchmark
    public void from(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.parallel.ParallelFlowable<Integer> parallel =
                io.reactivex.rxjava3.parallel.ParallelFlowable.from(state.source, state.parallelism);
        blackhole.consume(parallel);

        int rails = parallel.parallelism();
        @SuppressWarnings("unchecked")
        org.reactivestreams.Subscriber<Integer>[] subscribers =
                new org.reactivestreams.Subscriber[rails];

        for (int i = 0; i < rails; i++) {
            subscribers[i] = new org.reactivestreams.Subscriber<Integer>() {
                org.reactivestreams.Subscription subscription;

                @Override
                public void onSubscribe(org.reactivestreams.Subscription s) {
                    this.subscription = s;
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
            blackhole.consume(subscribers[i]);
        }

        parallel.subscribe(subscribers);
        blackhole.consume(subscribers);
    }
}