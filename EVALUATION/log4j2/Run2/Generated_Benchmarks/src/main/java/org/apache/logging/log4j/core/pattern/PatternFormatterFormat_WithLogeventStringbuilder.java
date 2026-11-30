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

        @Param({"0", "16"})
        public int prefixSize;

        public org.apache.logging.log4j.core.pattern.PatternFormatter formatter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder buffer;
        public java.lang.String messageText;
        public java.lang.String prefixText;
        public org.apache.logging.log4j.message.Message message;

        @Setup
        public void setup() {
            this.messageText = buildText(this.messageSize, "pattern-formatter-message-");
            this.prefixText = buildText(this.prefixSize, "prefix-");
            this.message = new org.apache.logging.log4j.message.SimpleMessage(this.messageText);
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("benchmark.logger." + this.messageSize)
                    .setLoggerFqcn(PatternFormatterFormat_WithLogeventStringbuilder.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setThreadName(java.lang.Thread.currentThread().getName())
                    .setMessage(this.message)
                    .build();
            this.formatter = new org.apache.logging.log4j.core.pattern.PatternFormatter(
                    org.apache.logging.log4j.core.pattern.MessagePatternConverter.newInstance(null, null),
                    new org.apache.logging.log4j.core.pattern.FormattingInfo(false, this.messageSize + 8, java.lang.Integer.MAX_VALUE, true));
            this.buffer = new java.lang.StringBuilder(this.prefixSize + this.messageSize + 32);
        }

        private java.lang.String buildText(int size, java.lang.String seed) {
            if (size <= 0) {
                return "x";
            }
            java.lang.StringBuilder builder = new java.lang.StringBuilder(size);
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
        localBuffer.append(state.prefixText);
        blackhole.consume(localBuffer);
        state.formatter.format(state.event, localBuffer);
        blackhole.consume(localBuffer);
        blackhole.consume(localBuffer.length());
        blackhole.consume(localBuffer.toString());
    }
}