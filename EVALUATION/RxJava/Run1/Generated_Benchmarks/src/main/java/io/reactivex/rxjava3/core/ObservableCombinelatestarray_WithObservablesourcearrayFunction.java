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
@State(Scope.Thread)
public class ObservableCombinelatestarray_WithObservablesourcearrayFunction {

    @Param({"10", "100"})
    public int itemCount;

    @Param({"2", "4"})
    public int sourceCount;

    public io.reactivex.rxjava3.core.ObservableSource<Integer>[] sources;
    public io.reactivex.rxjava3.functions.Function<Object[], Integer> combiner;

    @Setup(Level.Trial)
    public void setup() {
        @SuppressWarnings("unchecked")
        io.reactivex.rxjava3.core.ObservableSource<Integer>[] localSources =
                (io.reactivex.rxjava3.core.ObservableSource<Integer>[]) new io.reactivex.rxjava3.core.ObservableSource[sourceCount];

        for (int i = 0; i < sourceCount; i++) {
            Integer[] values = new Integer[itemCount];
            for (int j = 0; j < itemCount; j++) {
                values[j] = i + j;
            }
            localSources[i] = io.reactivex.rxjava3.core.Observable.fromArray(values);
        }

        this.sources = localSources;
        this.combiner = new io.reactivex.rxjava3.functions.Function<Object[], Integer>() {
            @Override
            public Integer apply(Object[] objects) {
                int sum = 0;
                for (Object object : objects) {
                    sum += ((Integer) object).intValue();
                }
                return sum;
            }
        };
    }

    @Benchmark
    public void combineLatestArray(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<Integer> observable =
                io.reactivex.rxjava3.core.Observable.combineLatestArray(sources, combiner);
        blackhole.consume(observable);
        java.util.List<Integer> results = observable.toList().blockingGet();
        blackhole.consume(results);
        for (Integer value : results) {
            blackhole.consume(value);
        }
    }
}