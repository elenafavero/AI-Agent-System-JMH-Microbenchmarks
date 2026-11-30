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
public class DatePatternConverterFormat_WithStringbuilderObjectarray {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"ISO8601", "yyyy-MM-dd HH:mm:ss,SSS"})
        public java.lang.String pattern;

        @Param({"64", "256"})
        public int bufferCapacity;

        @Param({"2", "8"})
        public int objectCount;

        public org.apache.logging.log4j.core.pattern.DatePatternConverter converter;
        public java.lang.StringBuilder buffer;
        public java.lang.Object[] objects;
        public long timestampMillis;
        public java.lang.String payload;

        @Setup
        public void setup() {
            this.timestampMillis = 1704067200123L + this.bufferCapacity + this.objectCount;
            this.payload = "payload-" + this.pattern + '-' + this.objectCount;
            this.converter = org.apache.logging.log4j.core.pattern.DatePatternConverter.newInstance(new java.lang.String[] {this.pattern});
            this.buffer = new java.lang.StringBuilder(this.bufferCapacity);
            this.objects = new java.lang.Object[this.objectCount];
            this.objects[0] = this.payload;
            if (this.objectCount > 1) {
                this.objects[1] = new java.util.Date(this.timestampMillis);
            }
            for (int i = 2; i < this.objectCount; i++) {
                this.objects[i] = java.lang.Long.valueOf(this.timestampMillis + i);
            }
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.StringBuilder buffer = state.buffer;
        java.lang.Object[] objects = state.objects;
        blackhole.consume(buffer);
        blackhole.consume(objects);
        buffer.setLength(0);
        for (java.lang.Object object : objects) {
            blackhole.consume(object);
        }
        state.converter.format(buffer, objects);
        blackhole.consume(buffer);
        blackhole.consume(buffer.length());
        if (buffer.length() > 0) {
            blackhole.consume(buffer.charAt(0));
            blackhole.consume(buffer.toString());
        }
    }
}