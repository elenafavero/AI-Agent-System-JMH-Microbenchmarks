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
public class FlowableReplay_WithFunctionIntBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"8", "64"})
        public int bufferSize;

        @Param({"true", "false"})
        public boolean eagerTruncate;

        public int multiplier;
        public io.reactivex.rxjava3.core.Flowable<java.lang.Integer> source;
        public io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.core.Flowable<java.lang.Integer>, org.reactivestreams.Publisher<java.lang.Integer>> selector;

        @Setup(Level.Trial)
        public void setup() {
            multiplier = 3;
            source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount);
            selector = new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.core.Flowable<java.lang.Integer>, org.reactivestreams.Publisher<java.lang.Integer>>() {
                @Override
                public org.reactivestreams.Publisher<java.lang.Integer> apply(io.reactivex.rxjava3.core.Flowable<java.lang.Integer> f) {
                    return f.map(new io.reactivex.rxjava3.functions.Function<java.lang.Integer, java.lang.Integer>() {
                        @Override
                        public java.lang.Integer apply(java.lang.Integer v) {
                            return v * multiplier;
                        }
                    });
                }
            };
        }
    }

    @Benchmark
    public void replay(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> replayed = state.source.replay(state.selector, state.bufferSize, state.eagerTruncate);
        blackhole.consume(replayed);
        java.util.List<java.lang.Integer> values = replayed.toList().blockingGet();
        blackhole.consume(values);
        for (java.lang.Integer v : values) {
            blackhole.consume(v);
        }
    }
}