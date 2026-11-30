package io.reactivex.rxjava3.core;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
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
public class ObservableSample_WithLongTimeunit {

    @Param({"128", "1024"})
    public int itemCount;

    @Param({"1", "10"})
    public long period;

    public java.util.concurrent.TimeUnit unit;
    public long sourcePeriodNanos;
    public long awaitNanos;

    @Setup
    public void setup() {
        unit = java.util.concurrent.TimeUnit.NANOSECONDS;
        sourcePeriodNanos = 1L;
        awaitNanos = ((long) itemCount + period + 1L) * sourcePeriodNanos;
    }

    @Benchmark
    public void sample(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.schedulers.TestScheduler scheduler = new io.reactivex.rxjava3.schedulers.TestScheduler();
        blackhole.consume(scheduler);

        io.reactivex.rxjava3.core.Observable<java.lang.Long> source =
                io.reactivex.rxjava3.core.Observable.intervalRange(0L, itemCount, 0L, sourcePeriodNanos, unit, scheduler);
        blackhole.consume(source);

        io.reactivex.rxjava3.core.Observable<java.lang.Long> sampled = source.sample(period, unit, scheduler);
        blackhole.consume(sampled);

        final long[] sum = new long[1];
        final long[] count = new long[1];
        final long[] last = new long[1];
        final boolean[] completed = new boolean[1];

        io.reactivex.rxjava3.disposables.Disposable disposable =
                sampled.subscribe(
                        new io.reactivex.rxjava3.functions.Consumer<java.lang.Long>() {
                            @Override
                            public void accept(java.lang.Long value) {
                                long v = value.longValue();
                                sum[0] += v;
                                count[0]++;
                                last[0] = v;
                            }
                        },
                        new io.reactivex.rxjava3.functions.Consumer<java.lang.Throwable>() {
                            @Override
                            public void accept(java.lang.Throwable error) {
                                throw new RuntimeException(error);
                            }
                        },
                        new io.reactivex.rxjava3.functions.Action() {
                            @Override
                            public void run() {
                                completed[0] = true;
                            }
                        });

        blackhole.consume(disposable);

        scheduler.advanceTimeBy(awaitNanos, unit);

        if (!completed[0]) {
            throw new IllegalStateException("Sequence did not complete");
        }

        blackhole.consume(sum[0]);
        blackhole.consume(count[0]);
        blackhole.consume(last[0]);
        blackhole.consume(completed[0]);
        blackhole.consume(disposable.isDisposed());
    }
}