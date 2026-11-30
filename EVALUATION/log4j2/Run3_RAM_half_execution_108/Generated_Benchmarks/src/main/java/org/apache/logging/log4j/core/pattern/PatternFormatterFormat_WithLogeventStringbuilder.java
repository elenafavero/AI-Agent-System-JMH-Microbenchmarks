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
public class PatternFormatterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"32", "256"})
        public int messageSize;

        @Param({"true", "false"})
        public boolean useDefaultFormattingInfo;

        public org.apache.logging.log4j.core.pattern.PatternFormatter formatter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder buffer;
        public java.lang.String loggerName;
        public java.lang.String messageText;
        public java.lang.String threadName;
        public long timestamp;

        @Setup
        public void setup() {
            loggerName = "benchmark.logger.PatternFormatter";
            threadName = java.lang.Thread.currentThread().getName();
            timestamp = java.lang.System.currentTimeMillis();
            messageText = buildMessage(messageSize);

            org.apache.logging.log4j.core.pattern.LogEventPatternConverter converter =
                    org.apache.logging.log4j.core.pattern.MessagePatternConverter.newInstance(null, null);

            org.apache.logging.log4j.core.pattern.FormattingInfo formattingInfo = useDefaultFormattingInfo
                    ? org.apache.logging.log4j.core.pattern.FormattingInfo.getDefault()
                    : new org.apache.logging.log4j.core.pattern.FormattingInfo(false, messageSize + 8, messageSize + 32, true);

            formatter = new org.apache.logging.log4j.core.pattern.PatternFormatter(converter, formattingInfo);

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(PatternFormatterFormat_WithLogeventStringbuilder.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(threadName)
                    .setTimeMillis(timestamp)
                    .build();

            buffer = new java.lang.StringBuilder(messageSize + 64);
        }

        private java.lang.String buildMessage(int size) {
            java.lang.StringBuilder sb = new java.lang.StringBuilder(size);
            while (sb.length() < size) {
                sb.append("log4j-pattern-benchmark-");
            }
            sb.setLength(size);
            return sb.toString();
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.buffer.setLength(0);
        blackhole.consume(state.event);
        blackhole.consume(state.buffer);
        state.formatter.format(state.event, state.buffer);
        blackhole.consume(state.buffer);
        blackhole.consume(state.buffer.length());
        blackhole.consume(state.buffer.toString());
    }
}