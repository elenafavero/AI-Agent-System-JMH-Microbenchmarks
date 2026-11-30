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
public class ThrowablePatternConverterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"8", "32"})
        public int stackDepth;

        @Param({"64", "256"})
        public int messageSize;

        public org.apache.logging.log4j.core.pattern.ThrowablePatternConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder buffer;
        public java.lang.String loggerName;
        public java.lang.String threadName;
        public java.lang.String messageText;
        public long timestamp;
        public org.apache.logging.log4j.core.config.Configuration configuration;

        @Setup
        public void setup() {
            loggerName = "benchmark.logger.throwable";
            threadName = java.lang.Thread.currentThread().getName();
            timestamp = java.lang.System.currentTimeMillis();
            messageText = createMessage(messageSize);
            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            converter = org.apache.logging.log4j.core.pattern.ThrowablePatternConverter.newInstance(configuration, new java.lang.String[] {"full"});
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(ThrowablePatternConverterFormat_WithLogeventStringbuilder.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.ERROR)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThrown(createThrowable(stackDepth, messageSize))
                    .setThreadName(threadName)
                    .setTimeMillis(timestamp)
                    .build();
            buffer = new java.lang.StringBuilder(stackDepth * 256 + messageSize);
        }

        private java.lang.String createMessage(final int size) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder(size);
            while (builder.length() < size) {
                builder.append("throwable-format-message-");
            }
            return builder.substring(0, size);
        }

        private java.lang.Throwable createThrowable(final int depth, final int size) {
            java.lang.RuntimeException current = new java.lang.RuntimeException(createMessage(size));
            for (int i = 0; i < depth; i++) {
                current = new java.lang.RuntimeException(createMessage(size) + "-" + i, current);
            }
            current.fillInStackTrace();
            return current;
        }
    }

    @Benchmark
    public void format(final BenchmarkState state, final org.openjdk.jmh.infra.Blackhole blackhole) {
        state.buffer.setLength(0);
        blackhole.consume(state.event);
        blackhole.consume(state.buffer);
        state.converter.format(state.event, state.buffer);
        blackhole.consume(state.buffer);
        blackhole.consume(state.buffer.length());
        blackhole.consume(state.buffer.toString());
    }
}