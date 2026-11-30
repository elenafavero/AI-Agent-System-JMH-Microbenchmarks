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
@Fork(3)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Threads(1)
public class DatePatternConverterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"ISO8601", "yyyy-MM-dd HH:mm:ss,SSS"})
        public java.lang.String pattern;

        @Param({"32", "256"})
        public int messageSize;

        public org.apache.logging.log4j.core.pattern.DatePatternConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder output;
        public java.lang.String loggerName;
        public java.lang.String messageText;
        public org.apache.logging.log4j.message.Message message;
        public long timestampMillis;

        @Setup
        public void setup() {
            this.loggerName = buildText(this.messageSize, "benchmark.logger.");
            this.messageText = buildText(this.messageSize, "date-pattern-message-");
            this.message = new org.apache.logging.log4j.message.SimpleMessage(this.messageText);
            this.timestampMillis = 1704067200123L + this.messageSize;
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLoggerFqcn(DatePatternConverterFormat_WithLogeventStringbuilder.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setThreadName(java.lang.Thread.currentThread().getName())
                    .setMessage(this.message)
                    .setTimeMillis(this.timestampMillis)
                    .build();
            this.converter = org.apache.logging.log4j.core.pattern.DatePatternConverter.newInstance(new java.lang.String[] {this.pattern});
            this.output = new java.lang.StringBuilder(this.messageSize + 64);
        }

        private java.lang.String buildText(int size, java.lang.String seed) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder(size);
            while (builder.length() < size) {
                builder.append(seed);
            }
            return builder.substring(0, size);
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.output.setLength(0);
        blackhole.consume(state.output);
        blackhole.consume(state.event);
        blackhole.consume(state.converter);
        state.converter.format(state.event, state.output);
        blackhole.consume(state.output);
        blackhole.consume(state.output.toString());
    }
}