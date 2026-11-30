package io.reactivex.rxjava3.processors;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Group;
import org.openjdk.jmh.annotations.GroupThreads;
import org.openjdk.jmh.annotations.Level;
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
public class ReplayProcessorHasvalue_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int startValue;

        public io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processor;

        @Setup(Level.Iteration)
        public void setup() {
            this.processor = io.reactivex.rxjava3.processors.ReplayProcessor.create();
            this.startValue = this.itemCount;
            for (int i = 0; i < this.itemCount; i++) {
                java.lang.Integer value = java.lang.Integer.valueOf(this.startValue + i);
                this.processor.onNext(value);
            }
        }
    }

    @State(Scope.Group)
    public static class GroupBenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int startValue;

        public int nextValue;

        public io.reactivex.rxjava3.processors.ReplayProcessor<java.lang.Integer> processor;

        @Setup(Level.Iteration)
        public void setup() {
            this.processor = io.reactivex.rxjava3.processors.ReplayProcessor.create();
            this.startValue = this.itemCount;
            for (int i = 0; i < this.itemCount; i++) {
                java.lang.Integer value = java.lang.Integer.valueOf(this.startValue + i);
                this.processor.onNext(value);
            }
            this.nextValue = this.startValue + this.itemCount;
        }
    }

    @Benchmark
    public void hasValue(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.processor.hasValue();
        blackhole.consume(result);
    }

    @Benchmark
    @Group("concurrentHasValue")
    @GroupThreads(1)
    public void writer(GroupBenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Integer value = java.lang.Integer.valueOf(state.nextValue++);
        state.processor.onNext(value);
        blackhole.consume(value);
    }

    @Benchmark
    @Group("concurrentHasValue")
    @GroupThreads(3)
    public void reader(GroupBenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.processor.hasValue();
        blackhole.consume(result);
    }
}