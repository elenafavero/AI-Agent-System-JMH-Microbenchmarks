package io.reactivex.rxjava3.processors;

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
public class MulticastProcessorGetthrowable_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "1024"})
        public int prefetch;

        @Param({"true", "false"})
        public boolean delayError;

        public int value;
        public io.reactivex.rxjava3.processors.MulticastProcessor<java.lang.Integer> processor;

        @Setup
        public void setup() {
            processor = io.reactivex.rxjava3.processors.MulticastProcessor.create(prefetch, delayError);
            value = prefetch + 1;
            processor.start();
            processor.onNext(value);
            processor.onError(new java.lang.IllegalStateException(java.lang.String.valueOf(value)));
        }
    }

    @Benchmark
    public void getThrowable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Throwable result = state.processor.getThrowable();
        blackhole.consume(state.processor);
        blackhole.consume(result);
    }
}