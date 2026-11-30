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
public class ObservableBuffer_WithLongLongTimeunitScheduler {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"1", "10"})
        public long timespan;

        @Param({"1", "5"})
        public long timeskip;

        public java.util.concurrent.TimeUnit unit;
        public java.lang.Integer[] array;
        public io.reactivex.rxjava3.core.Observable<java.lang.Integer> source;
        public io.reactivex.rxjava3.schedulers.TestScheduler scheduler;
        public long maxTime;
        public long step;
        public int expectedSum;

        @Setup(Level.Trial)
        public void setup() {
            unit = java.util.concurrent.TimeUnit.MILLISECONDS;
            scheduler = new io.reactivex.rxjava3.schedulers.TestScheduler();

            array = new java.lang.Integer[itemCount];
            int sum = 0;
            for (int i = 0; i < itemCount; i++) {
                array[i] = java.lang.Integer.valueOf(i);
                sum += i;
            }
            expectedSum = sum;

            long localStep = timeskip;
            if (localStep <= 0L) {
                localStep = 1L;
            }
            step = localStep;
            maxTime = step * itemCount + timespan + timeskip;

            source = io.reactivex.rxjava3.core.Observable
                    .range(0, itemCount)
                    .concatMap(new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.ObservableSource<java.lang.Integer>>() {
                        @Override
                        public io.reactivex.rxjava3.core.ObservableSource<java.lang.Integer> apply(java.lang.Integer v) {
                            return io.reactivex.rxjava3.core.Observable.just(v)
                                    .delay(v.longValue() * step, unit, scheduler);
                        }
                    });
        }

        @Setup(Level.Iteration)
        public void resetScheduler() {
            scheduler = new io.reactivex.rxjava3.schedulers.TestScheduler();
            source = io.reactivex.rxjava3.core.Observable
                    .range(0, itemCount)
                    .concatMap(new io.reactivex.rxjava3.functions.Function<java.lang.Integer, io.reactivex.rxjava3.core.ObservableSource<java.lang.Integer>>() {
                        @Override
                        public io.reactivex.rxjava3.core.ObservableSource<java.lang.Integer> apply(java.lang.Integer v) {
                            return io.reactivex.rxjava3.core.Observable.just(v)
                                    .delay(v.longValue() * step, unit, scheduler);
                        }
                    });
        }
    }

    @Benchmark
    public void buffer(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.observers.DisposableObserver<java.util.List<java.lang.Integer>> observer =
                new io.reactivex.rxjava3.observers.DisposableObserver<java.util.List<java.lang.Integer>>() {
                    @Override
                    public void onNext(java.util.List<java.lang.Integer> list) {
                        blackhole.consume(list);
                        blackhole.consume(list.size());
                        for (java.lang.Integer v : list) {
                            blackhole.consume(v);
                            blackhole.consume(v.intValue());
                        }
                    }

                    @Override
                    public void onError(java.lang.Throwable e) {
                        throw new RuntimeException(e);
                    }

                    @Override
                    public void onComplete() {
                        blackhole.consume(Boolean.TRUE);
                    }
                };

        state.source
                .buffer(state.timespan, state.timeskip, state.unit, state.scheduler)
                .subscribe(observer);

        state.scheduler.advanceTimeTo(state.maxTime, state.unit);

        blackhole.consume(observer);
        blackhole.consume(state.expectedSum);
        blackhole.consume(state.maxTime);
    }
}