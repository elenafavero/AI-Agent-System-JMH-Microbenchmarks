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
public class MaybeFlatmappublisher_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;
        public Maybe<Integer> source;
        public io.reactivex.rxjava3.functions.Function<Integer, org.reactivestreams.Publisher<? extends Integer>> mapper;
        public org.reactivestreams.Subscriber<Integer> subscriber;

        @Setup(Level.Trial)
        public void setup() {
            baseValue = 7;
            source = Maybe.just(baseValue);
            mapper = new io.reactivex.rxjava3.functions.Function<Integer, org.reactivestreams.Publisher<? extends Integer>>() {
                @Override
                public org.reactivestreams.Publisher<? extends Integer> apply(Integer v) {
                    return Flowable.range(v, itemCount);
                }
            };
        }
    }

    @Benchmark
    public void flatMapPublisher(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        blackhole.consume(state.baseValue);
        blackhole.consume(state.itemCount);
        blackhole.consume(state.source);
        blackhole.consume(state.mapper);

        Flowable<Integer> flowable = state.source.flatMapPublisher(state.mapper);
        blackhole.consume(flowable);

        flowable.blockingSubscribe(blackhole::consume);
    }
}