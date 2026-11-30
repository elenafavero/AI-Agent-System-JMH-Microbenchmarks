package org.apache.logging.log4j.core.pattern;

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
public class DatePatternConverterFormat_WithInstantStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"yyyy-MM-dd HH:mm:ss,SSS", "UNIX_MILLIS"})
        public String pattern;

        @Param({"32", "256"})
        public int bufferCapacity;

        public org.apache.logging.log4j.core.pattern.DatePatternConverter converter;
        public org.apache.logging.log4j.core.time.MutableInstant instant;
        public java.lang.StringBuilder buffer;
        public long epochMillisecond;
        public int nanoOfMillisecond;

        @Setup
        public void setup() {
            epochMillisecond = java.lang.System.currentTimeMillis();
            nanoOfMillisecond = 123456;
            converter = org.apache.logging.log4j.core.pattern.DatePatternConverter.newInstance(new java.lang.String[] {pattern});
            instant = new org.apache.logging.log4j.core.time.MutableInstant();
            instant.initFromEpochMilli(epochMillisecond, nanoOfMillisecond);
            buffer = new java.lang.StringBuilder(bufferCapacity);
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.buffer.setLength(0);
        blackhole.consume(state.converter);
        blackhole.consume(state.instant);
        blackhole.consume(state.buffer);
        state.converter.format(state.instant, state.buffer);
        blackhole.consume(state.buffer);
        blackhole.consume(state.buffer.length());
        blackhole.consume(state.buffer.toString());
    }
}