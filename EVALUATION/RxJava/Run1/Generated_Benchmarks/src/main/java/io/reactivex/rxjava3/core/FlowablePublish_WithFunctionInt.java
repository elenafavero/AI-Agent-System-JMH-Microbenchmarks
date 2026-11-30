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
public class FlowablePublish_WithFunctionInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"8", "128"})
        public int prefetch;

        public int multiplier;
        public io.reactivex.rxjava3.core.Flowable<Integer> source;
        public io.reactivex.rxjava3.functions.Function<? super io.reactivex.rxjava3.core.Flowable<Integer>, ? extends org.reactivestreams.Publisher<? extends Integer>> selector;

        @Setup(Level.Trial)
        public void setup() {
            multiplier = 3;
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            selector = new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.core.Flowable<Integer>, org.reactivestreams.Publisher<? extends Integer>>() {
                @Override
                public org.reactivestreams.Publisher<? extends Integer> apply(io.reactivex.rxjava3.core.Flowable<Integer> flowable) {
                    return flowable.map(new io.reactivex.rxjava3.functions.Function<Integer, Integer>() {
                        @Override
                        public Integer apply(Integer v) {
                            return v * multiplier;
                        }
                    }).filter(new io.reactivex.rxjava3.functions.Predicate<Integer>() {
                        @Override
                        public boolean test(Integer v) {
                            return (v & 1) == 0;
                        }
                    });
                }
            };
        }
    }

    @Benchmark
    public void publish(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<Integer> published = state.source.publish(state.selector, state.prefetch);
        blackhole.consume(published);
        java.util.List<Integer> result = published.toList().blockingGet();
        blackhole.consume(result);
        for (Integer v : result) {
            blackhole.consume(v);
        }
    }
}