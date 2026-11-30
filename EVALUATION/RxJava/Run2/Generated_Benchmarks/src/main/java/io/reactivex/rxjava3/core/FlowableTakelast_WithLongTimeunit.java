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
public class FlowableTakelast_WithLongTimeunit {

    @Param({"128", "1024"})
    public int itemCount;

    @Param({"1", "10"})
    public long time;

    public java.util.concurrent.TimeUnit unit;
    public Flowable<Integer> source;

    @Setup(Level.Trial)
    public void setup() {
        unit = java.util.concurrent.TimeUnit.DAYS;
        source = Flowable.range(0, itemCount);
    }

    @Benchmark
    public void takeLast(org.openjdk.jmh.infra.Blackhole blackhole) {
        Flowable<Integer> flowable = source.takeLast(time, unit);
        blackhole.consume(flowable);
        java.util.List<Integer> values = flowable.toList().blockingGet();
        blackhole.consume(values);
    }
}