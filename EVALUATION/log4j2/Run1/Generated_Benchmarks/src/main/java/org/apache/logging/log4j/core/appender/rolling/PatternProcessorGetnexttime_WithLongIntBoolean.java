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
public class PatternProcessorGetnexttime_WithLongIntBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1000", "60000", "3600000"})
        public long currentMillisOffset;

        @Param({"1", "7"})
        public int increment;

        @Param({"true", "false"})
        public boolean modulus;

        @Param({
                "logs/app-%d{yyyy-MM-dd}.log",
                "logs/app-%d{yyyy-MM-dd-HH-mm-ss}.log"
        })
        public String pattern;

        public long currentMillis;
        public org.apache.logging.log4j.core.appender.rolling.PatternProcessor patternProcessor;

        @Setup(Level.Trial)
        public void setup() {
            currentMillis = System.currentTimeMillis() - currentMillisOffset;
            patternProcessor = new org.apache.logging.log4j.core.appender.rolling.PatternProcessor(pattern);
        }
    }

    @Benchmark
    public void benchmarkGetNextTime(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.patternProcessor);
        blackhole.consume(state.currentMillis);
        blackhole.consume(state.increment);
        blackhole.consume(state.modulus);
        long result = state.patternProcessor.getNextTime(state.currentMillis, state.increment, state.modulus);
        blackhole.consume(result);
    }
}