package io.reactivex.rxjava3.parallel;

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
public class ParallelFlowableFrom_WithPublisher {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public java.util.List<Integer> items;

        @Setup(Level.Trial)
        public void setup() {
            items = new java.util.ArrayList<>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                items.add(i);
            }
        }
    }

    @Benchmark
    public void fromPublisher(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        org.reactivestreams.Publisher<Integer> source = io.reactivex.rxjava3.core.Flowable.fromIterable(state.items);
        blackhole.consume(source);
        io.reactivex.rxjava3.parallel.ParallelFlowable<Integer> parallelFlowable = io.reactivex.rxjava3.parallel.ParallelFlowable.from(source);
        blackhole.consume(parallelFlowable);
        java.util.List<Integer> result = parallelFlowable.sequential().toList().blockingGet();
        blackhole.consume(result);
    }
}