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
public class MaxLengthConverterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"64", "256"})
        public int messageSize;

        @Param({"32", "120"})
        public int maxLength;

        public org.apache.logging.log4j.core.pattern.MaxLengthConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder stringBuilder;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public java.lang.String pattern;
        public java.lang.String loggerName;
        public java.lang.String threadName;
        public long timestamp;
        public org.apache.logging.log4j.message.Message message;

        @Setup
        public void setup() {
            configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
            pattern = "%m";
            loggerName = "benchmark.logger.MaxLengthConverter";
            threadName = java.lang.Thread.currentThread().getName();
            timestamp = java.lang.System.currentTimeMillis();
            message = new org.apache.logging.log4j.message.SimpleMessage(buildMessage(messageSize));
            converter = org.apache.logging.log4j.core.pattern.MaxLengthConverter.newInstance(
                    configuration,
                    new java.lang.String[]{pattern, java.lang.Integer.toString(maxLength)});
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(MaxLengthConverterFormat_WithLogeventStringbuilder.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(message)
                    .setThreadName(threadName)
                    .setTimeMillis(timestamp)
                    .build();
            stringBuilder = new java.lang.StringBuilder(messageSize + maxLength + 32);
        }

        private java.lang.String buildMessage(final int size) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder(size + 32);
            builder.append("message-");
            while (builder.length() < size) {
                builder.append("abcdefghijklmnopqrstuvwxyz0123456789");
            }
            builder.setLength(size);
            return builder.toString();
        }
    }

    @Benchmark
    public void format(final BenchmarkState state, final org.openjdk.jmh.infra.Blackhole blackhole) {
        state.stringBuilder.setLength(0);
        blackhole.consume(state.converter);
        blackhole.consume(state.event);
        blackhole.consume(state.stringBuilder);
        state.converter.format(state.event, state.stringBuilder);
        blackhole.consume(state.stringBuilder);
        blackhole.consume(state.stringBuilder.length());
        blackhole.consume(state.stringBuilder.toString());
    }
}