package org.apache.logging.log4j.core.pattern;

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
public class DatePatternConverterFormat_WithObjectStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"ISO8601", "yyyy-MM-dd HH:mm:ss,SSS"})
        public java.lang.String pattern;

        @Param({"date", "long"})
        public java.lang.String objectKind;

        @Param({"32", "256"})
        public int initialBufferSize;

        public org.apache.logging.log4j.core.pattern.DatePatternConverter converter;
        public java.lang.Object object;
        public java.lang.StringBuilder buffer;
        public long epochMillis;

        @Setup(Level.Trial)
        public void setup() {
            epochMillis = System.currentTimeMillis() - 123456789L;
            converter = org.apache.logging.log4j.core.pattern.DatePatternConverter.newInstance(new java.lang.String[]{pattern});
            if ("date".equals(objectKind)) {
                object = new java.util.Date(epochMillis);
            } else {
                object = java.lang.Long.valueOf(epochMillis);
            }
            buffer = new java.lang.StringBuilder(initialBufferSize);
        }

        @Setup(Level.Invocation)
        public void resetBuffer() {
            buffer.setLength(0);
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.converter);
        blackhole.consume(state.object);
        blackhole.consume(state.buffer);
        state.converter.format(state.object, state.buffer);
        blackhole.consume(state.buffer.length());
        blackhole.consume(state.buffer.toString());
    }
}