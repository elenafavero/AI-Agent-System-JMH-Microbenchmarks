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
public class FlowableReplay_WithFunctionInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"8", "64"})
        public int bufferSize;

        public int multiplier;
        public Flowable<Integer> source;
        public io.reactivex.rxjava3.functions.Function<Flowable<Integer>, org.reactivestreams.Publisher<Integer>> selector;

        @Setup(Level.Trial)
        public void setup() {
            multiplier = 3;
            source = Flowable.range(1, itemCount);
            selector = new io.reactivex.rxjava3.functions.Function<Flowable<Integer>, org.reactivestreams.Publisher<Integer>>() {
                @Override
                public org.reactivestreams.Publisher<Integer> apply(Flowable<Integer> f) {
                    return f.map(new io.reactivex.rxjava3.functions.Function<Integer, Integer>() {
                        @Override
                        public Integer apply(Integer v) {
                            return v * multiplier;
                        }
                    });
                }
            };
        }
    }

    @Benchmark
    public void replay(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        Flowable<Integer> replayed = state.source.replay(state.selector, state.bufferSize);
        blackhole.consume(replayed);
        java.util.List<Integer> values = replayed.toList().blockingGet();
        blackhole.consume(values);
        for (Integer v : values) {
            blackhole.consume(v);
        }
    }
}