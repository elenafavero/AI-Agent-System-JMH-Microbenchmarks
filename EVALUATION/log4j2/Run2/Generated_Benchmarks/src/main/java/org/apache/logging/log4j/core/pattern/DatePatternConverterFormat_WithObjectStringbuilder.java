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

        @Param({"ISO8601", "yyyy-MM-dd HH:mm:ss,SSS"})
        public java.lang.String pattern;

        @Param({"64", "256"})
        public int bufferCapacity;

        @Param({"date", "long"})
        public java.lang.String objectKind;

        public org.apache.logging.log4j.core.pattern.DatePatternConverter converter;
        public java.lang.Object inputObject;
        public java.lang.StringBuilder buffer;
        public long timestampMillis;

        @Setup
        public void setup() {
            this.timestampMillis = 1704067200123L + this.bufferCapacity;
            this.converter = org.apache.logging.log4j.core.pattern.DatePatternConverter.newInstance(new java.lang.String[] {this.pattern});
            if ("date".equals(this.objectKind)) {
                this.inputObject = new java.util.Date(this.timestampMillis);
            } else {
                this.inputObject = java.lang.Long.valueOf(this.timestampMillis);
            }
            this.buffer = new java.lang.StringBuilder(this.bufferCapacity);
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Object object = state.inputObject;
        java.lang.StringBuilder buffer = state.buffer;
        blackhole.consume(object);
        buffer.setLength(0);
        blackhole.consume(buffer);
        state.converter.format(object, buffer);
        blackhole.consume(buffer);
        blackhole.consume(buffer.length());
        if (buffer.length() > 0) {
            blackhole.consume(buffer.charAt(0));
            blackhole.consume(buffer.toString());
        }
    }
}