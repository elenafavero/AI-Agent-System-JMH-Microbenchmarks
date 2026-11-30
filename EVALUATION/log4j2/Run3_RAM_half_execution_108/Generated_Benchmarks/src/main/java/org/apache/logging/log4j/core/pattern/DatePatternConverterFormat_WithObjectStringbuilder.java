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
public class DatePatternConverterFormat_WithObjectStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"yyyy-MM-dd HH:mm:ss,SSS", "UNIX_MILLIS"})
        public java.lang.String pattern;

        @Param({"32", "256"})
        public int bufferCapacity;

        @Param({"1700000000123", "1712345678901"})
        public long timestamp;

        public org.apache.logging.log4j.core.pattern.DatePatternConverter converter;
        public java.util.Date objectValue;
        public java.lang.StringBuilder buffer;

        @Setup
        public void setup() {
            this.converter = org.apache.logging.log4j.core.pattern.DatePatternConverter.newInstance(new java.lang.String[] {this.pattern});
            this.objectValue = new java.util.Date(this.timestamp);
            this.buffer = new java.lang.StringBuilder(this.bufferCapacity);
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.buffer.setLength(0);
        java.lang.Object object = state.objectValue;
        blackhole.consume(state.converter);
        blackhole.consume(object);
        blackhole.consume(state.buffer);
        state.converter.format(object, state.buffer);
        blackhole.consume(state.buffer);
        blackhole.consume(state.buffer.length());
        blackhole.consume(state.buffer.toString());
    }
}