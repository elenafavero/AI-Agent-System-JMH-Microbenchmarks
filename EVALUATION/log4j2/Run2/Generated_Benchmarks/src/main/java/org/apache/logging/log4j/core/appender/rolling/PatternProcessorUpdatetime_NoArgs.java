package org.apache.logging.log4j.core.appender.rolling;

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
public class PatternProcessorUpdatetime_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"logs/app-%d{yyyy-MM-dd-HH}.log.gz", "logs/app-%d{yyyy-MM-dd-HH-mm-ss}.log.gz"})
        public String pattern;

        @Param({"10", "100"})
        public int batchSize;

        public org.apache.logging.log4j.core.appender.rolling.PatternProcessor processor;

        @Setup(Level.Iteration)
        public void setup() {
            processor = new org.apache.logging.log4j.core.appender.rolling.PatternProcessor(pattern);
            for (int i = 0; i < batchSize; i++) {
                processor.updateTime();
            }
        }
    }

    @Benchmark
    public void updateTime(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.appender.rolling.PatternProcessor processor = state.processor;
        blackhole.consume(processor);
        processor.updateTime();
        blackhole.consume(processor.toString());
    }
}