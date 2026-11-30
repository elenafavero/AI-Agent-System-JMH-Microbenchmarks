package io.reactivex.rxjava3.processors;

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
public class MulticastProcessorHascomplete_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "256"})
        public int prefetch;

        @Param({"false", "true"})
        public boolean complete;

        public io.reactivex.rxjava3.processors.MulticastProcessor<Integer> processor;
        public int inputValue;

        @Setup(Level.Trial)
        public void setup() {
            inputValue = prefetch;
            processor = io.reactivex.rxjava3.processors.MulticastProcessor.create(prefetch);
            processor.start();
            processor.onNext(inputValue);
            if (complete) {
                processor.onComplete();
            }
        }
    }

    @Benchmark
    public void hasComplete(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        io.reactivex.rxjava3.processors.MulticastProcessor<Integer> processor = state.processor;
        blackhole.consume(processor);
        boolean result = processor.hasComplete();
        blackhole.consume(result);
    }
}