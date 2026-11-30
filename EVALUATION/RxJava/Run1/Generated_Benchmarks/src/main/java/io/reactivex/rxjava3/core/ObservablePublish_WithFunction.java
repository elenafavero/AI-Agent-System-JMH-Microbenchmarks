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
public class ObservablePublish_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int itemCount;

        public int multiplier;
        public io.reactivex.rxjava3.core.Observable<Integer> source;
        public io.reactivex.rxjava3.functions.Function<? super io.reactivex.rxjava3.core.Observable<Integer>, ? extends io.reactivex.rxjava3.core.ObservableSource<Integer>> selector;

        @Setup(Level.Trial)
        public void setup() {
            multiplier = 3;
            source = io.reactivex.rxjava3.core.Observable.range(1, itemCount);
            selector = new io.reactivex.rxjava3.functions.Function<io.reactivex.rxjava3.core.Observable<Integer>, io.reactivex.rxjava3.core.ObservableSource<Integer>>() {
                @Override
                public io.reactivex.rxjava3.core.ObservableSource<Integer> apply(io.reactivex.rxjava3.core.Observable<Integer> upstream) {
                    return upstream.map(new io.reactivex.rxjava3.functions.Function<Integer, Integer>() {
                        @Override
                        public Integer apply(Integer value) {
                            return value * multiplier;
                        }
                    });
                }
            };
        }
    }

    @Benchmark
    public void publish(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<Integer> published = state.source.publish(state.selector);
        blackhole.consume(published);
        java.util.List<Integer> result = published.toList().blockingGet();
        blackhole.consume(result);
    }
}