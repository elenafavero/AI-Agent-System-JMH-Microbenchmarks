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
public class ObservableFlatmapcompletable_WithFunctionBoolean {

    @Param({"10", "1000"})
    public int itemCount;

    @Param({"true", "false"})
    public boolean delayErrors;

    public int completionValue;

    public java.lang.Integer[] values;
    public io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource> mapper;

    @Setup(Level.Trial)
    public void setup() {
        values = new java.lang.Integer[itemCount];
        completionValue = 777;
        java.util.Arrays.fill(values, java.lang.Integer.valueOf(completionValue));
        mapper = new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.CompletableSource>() {
            @Override
            public io.reactivex.rxjava3.core.CompletableSource apply(final java.lang.Integer v) throws java.lang.Throwable {
                return io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                    @Override
                    public void run() throws java.lang.Throwable {
                        java.lang.Integer x = java.lang.Integer.valueOf(v.intValue() + completionValue);
                        if (x.intValue() == java.lang.Integer.MIN_VALUE) {
                            throw new java.lang.IllegalStateException(x.toString());
                        }
                    }
                });
            }
        };
    }

    @Benchmark
    public void flatMapCompletable(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Observable<java.lang.Integer> source = io.reactivex.rxjava3.core.Observable.fromArray(values);
        blackhole.consume(source);
        io.reactivex.rxjava3.core.Completable result = source.flatMapCompletable(mapper, delayErrors);
        blackhole.consume(result);
        result.blockingAwait();
        blackhole.consume(completionValue);
    }
}