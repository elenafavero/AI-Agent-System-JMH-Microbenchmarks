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
        @Param({"yyyy-MM-dd", "yyyy-MM-dd-HH-mm-ss-SSS", "yyyy-ww"})
        public String datePattern;

        @Param({"1", "7", "31"})
        public int increment;

        @Param({"true", "false"})
        public boolean modulus;

        @Param({"1704067200123", "1719792000456"})
        public long currentMillis;

        public org.apache.logging.log4j.core.appender.rolling.PatternProcessor patternProcessor;

        @Setup(Level.Trial)
        public void setup() {
            String pattern = "logs/app-%d{" + datePattern + "}.log";
            patternProcessor = new org.apache.logging.log4j.core.appender.rolling.PatternProcessor(pattern);
        }
    }

    @Benchmark
    public void getNextTime(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.appender.rolling.PatternProcessor processor = state.patternProcessor;
        long currentMillis = state.currentMillis;
        int increment = state.increment;
        boolean modulus = state.modulus;
        blackhole.consume(processor);
        blackhole.consume(currentMillis);
        blackhole.consume(increment);
        blackhole.consume(modulus);
        long result = processor.getNextTime(currentMillis, increment, modulus);
        blackhole.consume(result);
    }
}