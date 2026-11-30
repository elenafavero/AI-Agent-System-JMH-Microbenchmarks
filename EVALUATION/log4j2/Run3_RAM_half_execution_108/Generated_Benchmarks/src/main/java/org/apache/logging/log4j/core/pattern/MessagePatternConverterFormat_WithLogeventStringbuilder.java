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
public class MessagePatternConverterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"32", "256"})
        public int messageSize;

        @Param({"2", "8"})
        public int argumentCount;

        public org.apache.logging.log4j.core.pattern.MessagePatternConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder stringBuilder;
        public java.lang.String loggerName;
        public java.lang.String threadName;
        public long timestamp;
        public java.lang.String pattern;
        public java.lang.Object[] arguments;
        public org.apache.logging.log4j.message.Message message;

        @Setup
        public void setup() {
            loggerName = "benchmark.logger.MessagePatternConverter";
            threadName = java.lang.Thread.currentThread().getName();
            timestamp = java.lang.System.currentTimeMillis();
            pattern = buildPattern(argumentCount, messageSize);
            arguments = buildArguments(argumentCount, messageSize);
            message = new org.apache.logging.log4j.message.ParameterizedMessage(pattern, arguments);
            converter = org.apache.logging.log4j.core.pattern.MessagePatternConverter.newInstance(null, null);
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(MessagePatternConverterFormat_WithLogeventStringbuilder.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(message)
                    .setThreadName(threadName)
                    .setTimeMillis(timestamp)
                    .build();
            stringBuilder = new java.lang.StringBuilder(messageSize + argumentCount * 32);
        }

        private java.lang.String buildPattern(final int count, final int size) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder(size + count * 8);
            builder.append("prefix-");
            while (builder.length() < size / 2) {
                builder.append("segment");
                builder.append(builder.length());
                builder.append('-');
            }
            for (int i = 0; i < count; i++) {
                builder.append(" arg").append(i).append("={}");
            }
            builder.append(" suffix-");
            while (builder.length() < size) {
                builder.append('x');
            }
            return builder.toString();
        }

        private java.lang.Object[] buildArguments(final int count, final int size) {
            java.lang.Object[] values = new java.lang.Object[count];
            for (int i = 0; i < count; i++) {
                java.lang.StringBuilder builder = new java.lang.StringBuilder(size / count + 16);
                builder.append("value").append(i).append('-');
                while (builder.length() < (size / count) + 8) {
                    builder.append((char) ('a' + (i % 26)));
                    builder.append(i);
                }
                values[i] = builder.toString();
            }
            return values;
        }
    }

    @Benchmark
    public void format(final BenchmarkState state, final org.openjdk.jmh.infra.Blackhole blackhole) {
        state.stringBuilder.setLength(0);
        blackhole.consume(state.converter);
        blackhole.consume(state.event);
        blackhole.consume(state.message);
        blackhole.consume(state.pattern);
        blackhole.consume(state.arguments);
        blackhole.consume(state.stringBuilder);
        state.converter.format(state.event, state.stringBuilder);
        blackhole.consume(state.stringBuilder);
        blackhole.consume(state.stringBuilder.length());
        blackhole.consume(state.stringBuilder.toString());
    }
}