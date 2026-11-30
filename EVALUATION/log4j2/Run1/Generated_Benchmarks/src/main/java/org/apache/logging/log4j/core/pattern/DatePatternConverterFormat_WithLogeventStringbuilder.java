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
public class DatePatternConverterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"ISO8601", "yyyy-MM-dd HH:mm:ss,SSS"})
        public java.lang.String pattern;

        @Param({"32", "256"})
        public int initialBufferSize;

        public org.apache.logging.log4j.core.pattern.DatePatternConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder output;
        public long timeMillis;
        public java.lang.String loggerName;
        public java.lang.String loggerFqcn;
        public java.lang.String messageText;

        @Setup(Level.Trial)
        public void setup() {
            loggerName = "benchmark.logger";
            loggerFqcn = "benchmark.Fqcn";
            messageText = "DatePatternConverter benchmark message payload";
            timeMillis = System.currentTimeMillis() - 123456789L;
            converter = org.apache.logging.log4j.core.pattern.DatePatternConverter.newInstance(new java.lang.String[] {pattern});
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(loggerFqcn)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setTimeMillis(timeMillis)
                    .build();
            output = new java.lang.StringBuilder(initialBufferSize);
        }

        @Setup(Level.Invocation)
        public void resetOutput() {
            output.setLength(0);
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.converter);
        blackhole.consume(state.event);
        blackhole.consume(state.output);
        state.converter.format(state.event, state.output);
        blackhole.consume(state.output.length());
        blackhole.consume(state.output.toString());
    }
}