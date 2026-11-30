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
public class ObservableSwitchmapcompletable_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"16", "64"})
        public int completionWork;

        public int[] values;
        public io.reactivex.rxjava3.core.Observable<Integer> source;
        public io.reactivex.rxjava3.functions.Function<Integer, io.reactivex.rxjava3.core.CompletableSource> mapper;

        @Setup(Level.Trial)
        public void setup() {
            values = new int[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }

            source = io.reactivex.rxjava3.core.Observable.fromArray(box(values));

            mapper = new io.reactivex.rxjava3.functions.Function<Integer, io.reactivex.rxjava3.core.CompletableSource>() {
                @Override
                public io.reactivex.rxjava3.core.CompletableSource apply(final Integer v) {
                    return io.reactivex.rxjava3.core.Completable.fromObservable(
                        io.reactivex.rxjava3.core.Observable.range(0, completionWork)
                            .map(new io.reactivex.rxjava3.functions.Function<Integer, Integer>() {
                                @Override
                                public Integer apply(Integer i) {
                                    return v + i;
                                }
                            })
                    );
                }
            };
        }

        static Integer[] box(int[] source) {
            Integer[] array = new Integer[source.length];
            for (int i = 0; i < source.length; i++) {
                array[i] = source[i];
            }
            return array;
        }
    }

    @Benchmark
    public void switchMapCompletable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Completable completable = state.source.switchMapCompletable(
            new io.reactivex.rxjava3.functions.Function<Integer, io.reactivex.rxjava3.core.CompletableSource>() {
                @Override
                public io.reactivex.rxjava3.core.CompletableSource apply(final Integer v) throws Throwable {
                    io.reactivex.rxjava3.functions.Function<Integer, io.reactivex.rxjava3.core.CompletableSource> mapper = state.mapper;
                    blackhole.consume(mapper);
                    io.reactivex.rxjava3.core.CompletableSource source = mapper.apply(v);
                    blackhole.consume(v);
                    blackhole.consume(source);
                    return source;
                }
            }
        );
        blackhole.consume(completable);
        completable.blockingAwait();
        blackhole.consume(state.source);
        blackhole.consume(state.mapper);
        blackhole.consume(state.itemCount);
        blackhole.consume(state.completionWork);
        blackhole.consume(state.values);
    }
}