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
public class DatePatternConverterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"yyyy-MM-dd HH:mm:ss,SSS", "UNIX_MILLIS"})
        public String pattern;

        @Param({"32", "256"})
        public int bufferCapacity;

        public org.apache.logging.log4j.core.pattern.DatePatternConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder output;
        public java.lang.String loggerName;
        public java.lang.String loggerFqcn;
        public java.lang.String threadName;
        public java.lang.String messageText;
        public long timestamp;

        @Setup
        public void setup() {
            loggerName = "benchmark.logger.DatePatternConverter";
            loggerFqcn = DatePatternConverterFormat_WithLogeventStringbuilder.class.getName();
            threadName = java.lang.Thread.currentThread().getName();
            messageText = "benchmark-message-for-date-formatting";
            timestamp = java.lang.System.currentTimeMillis();

            String[] options = new String[] {pattern};
            converter = org.apache.logging.log4j.core.pattern.DatePatternConverter.newInstance(options);

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(loggerFqcn)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(threadName)
                    .setTimeMillis(timestamp)
                    .build();

            output = new java.lang.StringBuilder(bufferCapacity);
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.output.setLength(0);
        blackhole.consume(state.converter);
        blackhole.consume(state.event);
        blackhole.consume(state.output);
        state.converter.format(state.event, state.output);
        blackhole.consume(state.output);
        blackhole.consume(state.output.length());
        blackhole.consume(state.output.toString());
    }
}