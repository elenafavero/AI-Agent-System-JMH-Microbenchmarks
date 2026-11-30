package org.apache.logging.log4j.core.appender;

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

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class RandomAccessFileAppenderNewbuilder_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"1", "16", "256"})
        public int builderCount;

        public int mask;

        @Setup
        public void setup() {
            mask = builderCount - 1;
        }
    }

    @Benchmark
    public void benchmarkNewBuilder(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.builderCount; i++) {
            org.apache.logging.log4j.core.appender.RandomAccessFileAppender.Builder<?> builder =
                    org.apache.logging.log4j.core.appender.RandomAccessFileAppender.newBuilder();
            blackhole.consume(builder);
            blackhole.consume(i & state.mask);
        }
    }
}