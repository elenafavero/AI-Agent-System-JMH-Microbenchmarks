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
public class BehaviorProcessorHasvalue_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int valueSeed;
        public io.reactivex.rxjava3.processors.BehaviorProcessor<java.lang.Integer> processor;

        @Setup(Level.Trial)
        public void setup() {
            valueSeed = 7;
            processor = io.reactivex.rxjava3.processors.BehaviorProcessor.create();
            for (int i = 0; i < itemCount; i++) {
                processor.onNext(valueSeed + i);
            }
        }
    }

    @Benchmark
    public void hasValue(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.processor.hasValue();
        blackhole.consume(result);
        blackhole.consume(state.processor);
    }
}