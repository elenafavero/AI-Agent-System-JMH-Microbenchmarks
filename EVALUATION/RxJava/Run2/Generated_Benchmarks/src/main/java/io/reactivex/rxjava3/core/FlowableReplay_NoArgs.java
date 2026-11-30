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
public class FlowableReplay_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.core.Flowable<Integer> source;
        public int start;

        @Setup(Level.Trial)
        public void setup() {
            start = 1;
            source = io.reactivex.rxjava3.core.Flowable.range(start, itemCount);
        }
    }

    @Benchmark
    public void replay(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.flowables.ConnectableFlowable<Integer> replayed = state.source.replay();
        blackhole.consume(replayed);

        io.reactivex.rxjava3.disposables.Disposable connection = replayed.connect();
        blackhole.consume(connection);

        replayed.blockingForEach(blackhole::consume);

        blackhole.consume(connection.isDisposed());
        connection.dispose();
        blackhole.consume(connection.isDisposed());
    }
}