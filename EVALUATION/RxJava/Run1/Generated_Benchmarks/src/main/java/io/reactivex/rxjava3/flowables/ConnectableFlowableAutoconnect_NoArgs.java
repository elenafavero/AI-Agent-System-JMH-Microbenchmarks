package io.reactivex.rxjava3.flowables;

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
public class ConnectableFlowableAutoconnect_NoArgs {

    @Param({"10", "1000"})
    public int itemCount;

    public io.reactivex.rxjava3.flowables.ConnectableFlowable<java.lang.Integer> source;

    @Setup(Level.Invocation)
    public void setup() {
        source = io.reactivex.rxjava3.core.Flowable.range(1, itemCount).publish();
    }

    @Benchmark
    public void autoConnect(org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.core.Flowable<java.lang.Integer> flowable = source.autoConnect();
        blackhole.consume(flowable);
        flowable.blockingSubscribe(blackhole::consume);
    }
}