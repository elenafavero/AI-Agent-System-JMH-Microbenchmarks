package io.reactivex.rxjava3.processors;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Group;
import org.openjdk.jmh.annotations.GroupThreads;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
public class AsyncProcessorGetvalue_NoArgs {

    @State(Scope.Group)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.processors.AsyncProcessor<java.lang.Integer> processor;
        public int baseValue;

        @Setup
        public void setup() {
            processor = io.reactivex.rxjava3.processors.AsyncProcessor.create();
            baseValue = itemCount;
            for (int i = 0; i < itemCount; i++) {
                processor.onNext(baseValue + i);
            }
            processor.onComplete();
        }
    }

    @Benchmark
    @Group("asyncProcessorGetValue")
    @GroupThreads(3)
    public void getValue(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        io.reactivex.rxjava3.processors.AsyncProcessor<java.lang.Integer> localProcessor = state.processor;
        blackhole.consume(localProcessor);
        java.lang.Integer value = localProcessor.getValue();
        blackhole.consume(value);
    }
}