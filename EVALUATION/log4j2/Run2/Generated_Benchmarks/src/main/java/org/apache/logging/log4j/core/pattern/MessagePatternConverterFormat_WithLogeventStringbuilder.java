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

        @Param({"8", "64"})
        public int bufferSeedSize;

        public org.apache.logging.log4j.core.pattern.MessagePatternConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder buffer;
        public java.lang.String messageText;
        public org.apache.logging.log4j.message.Message message;
        public java.lang.String seedText;

        @Setup
        public void setup() {
            this.messageText = buildText(this.messageSize, "message-pattern-converter-format-");
            this.seedText = buildText(this.bufferSeedSize, "seed-");
            this.message = new org.apache.logging.log4j.message.SimpleMessage(this.messageText);
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("benchmark.logger." + this.messageSize)
                    .setLoggerFqcn(MessagePatternConverterFormat_WithLogeventStringbuilder.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setThreadName(java.lang.Thread.currentThread().getName())
                    .setMessage(this.message)
                    .build();
            this.converter = org.apache.logging.log4j.core.pattern.MessagePatternConverter.newInstance(null, null);
            this.buffer = new java.lang.StringBuilder(this.bufferSeedSize + this.messageSize + 32);
            this.buffer.append(this.seedText);
        }

        private java.lang.String buildText(int size, java.lang.String seed) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder(size);
            while (builder.length() < size) {
                builder.append(seed);
            }
            if (builder.length() > size) {
                builder.setLength(size);
            }
            return builder.toString();
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.buffer.setLength(0);
        state.buffer.append(state.seedText);
        blackhole.consume(state.converter);
        blackhole.consume(state.event);
        blackhole.consume(state.message);
        blackhole.consume(state.seedText);
        state.converter.format(state.event, state.buffer);
        blackhole.consume(state.buffer);
        blackhole.consume(state.buffer.toString());
    }
}