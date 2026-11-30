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
public class BehaviorProcessorGetthrowable_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int valueSeed;

        public java.lang.String errorMessage;

        public io.reactivex.rxjava3.processors.BehaviorProcessor<java.lang.Integer> errorProcessor;

        public io.reactivex.rxjava3.processors.BehaviorProcessor<java.lang.Integer> activeProcessor;

        @Setup(Level.Trial)
        public void setup() {
            valueSeed = 123;
            errorMessage = "benchmark-error";

            activeProcessor = io.reactivex.rxjava3.processors.BehaviorProcessor.create();
            for (int i = 0; i < itemCount; i++) {
                activeProcessor.onNext(valueSeed + i);
            }

            errorProcessor = io.reactivex.rxjava3.processors.BehaviorProcessor.create();
            for (int i = 0; i < itemCount; i++) {
                errorProcessor.onNext(valueSeed + i);
            }
            errorProcessor.onError(new java.lang.IllegalStateException(errorMessage));
        }
    }

    @State(Scope.Group)
    public static class ConcurrentErrorState {
        @Param({"10", "1000"})
        public int itemCount;

        public int valueSeed;

        public java.lang.String errorMessage;

        public io.reactivex.rxjava3.processors.BehaviorProcessor<java.lang.Integer> processor;

        public volatile boolean terminated;

        @Setup(Level.Iteration)
        public void setup() {
            valueSeed = 123;
            errorMessage = "benchmark-error";
            terminated = false;
            processor = io.reactivex.rxjava3.processors.BehaviorProcessor.create();
            for (int i = 0; i < itemCount; i++) {
                processor.onNext(valueSeed + i);
            }
        }
    }

    @Benchmark
    public void getThrowableError(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Throwable throwable = state.errorProcessor.getThrowable();
        blackhole.consume(throwable);
    }

    @Benchmark
    public void getThrowableNoError(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Throwable throwable = state.activeProcessor.getThrowable();
        blackhole.consume(throwable);
    }

    @Group("concurrentError")
    @GroupThreads(3)
    @Benchmark
    public void readThrowableConcurrent(ConcurrentErrorState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Throwable throwable = state.processor.getThrowable();
        blackhole.consume(throwable);
        blackhole.consume(state.terminated);
    }

    @Group("concurrentError")
    @GroupThreads(1)
    @Benchmark
    public void terminateProcessorConcurrent(ConcurrentErrorState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        if (!state.terminated) {
            java.lang.IllegalStateException throwable = new java.lang.IllegalStateException(state.errorMessage);
            blackhole.consume(throwable);
            state.processor.onError(throwable);
            state.terminated = true;
        }
        java.lang.Throwable observed = state.processor.getThrowable();
        blackhole.consume(observed);
    }
}