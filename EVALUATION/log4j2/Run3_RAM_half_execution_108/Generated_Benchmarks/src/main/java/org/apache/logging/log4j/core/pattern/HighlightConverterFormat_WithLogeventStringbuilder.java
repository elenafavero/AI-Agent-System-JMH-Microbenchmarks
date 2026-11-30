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
public class HighlightConverterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"16", "128"})
        public int messageSize;

        public org.apache.logging.log4j.core.pattern.HighlightConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder buffer;
        public java.lang.String loggerName;
        public java.lang.String messageText;
        public java.lang.String[] options;

        @Setup
        public void setup() {
            loggerName = "benchmark.logger.HighlightConverterFormat";
            messageText = createMessage(messageSize);
            options = new java.lang.String[] {
                    "%-5level [%t] %c - %msg",
                    org.apache.logging.log4j.core.pattern.PatternParser.NO_CONSOLE_NO_ANSI + "=false, "
                            + org.apache.logging.log4j.core.pattern.PatternParser.DISABLE_ANSI + "=false"
            };
            converter = org.apache.logging.log4j.core.pattern.HighlightConverter.newInstance(null, options);
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setLoggerName(loggerName)
                    .setThreadName(java.lang.Thread.currentThread().getName())
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .build();
            buffer = new java.lang.StringBuilder(messageSize * 4);
        }

        private static java.lang.String createMessage(int size) {
            java.lang.String seed = "logevent-stringbuilder-workload-";
            java.lang.StringBuilder builder = new java.lang.StringBuilder(size + seed.length());
            while (builder.length() < size) {
                builder.append(seed);
            }
            builder.setLength(size);
            return builder.toString();
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.StringBuilder localBuffer = state.buffer;
        localBuffer.setLength(0);
        blackhole.consume(localBuffer);
        blackhole.consume(state.event);
        blackhole.consume(state.converter);
        state.converter.format(state.event, localBuffer);
        blackhole.consume(localBuffer);
        blackhole.consume(localBuffer.length());
        blackhole.consume(localBuffer.toString());
    }
}