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

        @Param({"16", "128"})
        public int initialBufferSize;

        public org.apache.logging.log4j.core.pattern.MessagePatternConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder buffer;
        public java.lang.String messageText;

        @Setup
        public void setup() {
            char[] chars = new char[messageSize];
            java.util.Arrays.fill(chars, 'M');
            messageText = new java.lang.String(chars) + " benchmark payload " + messageSize;
            converter = org.apache.logging.log4j.core.pattern.MessagePatternConverter.newInstance(
                    (org.apache.logging.log4j.core.config.Configuration) null,
                    (java.lang.String[]) null);
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("benchmark.logger")
                    .setLoggerFqcn("benchmark.Fqcn")
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setTimeMillis(System.currentTimeMillis())
                    .build();
            buffer = new java.lang.StringBuilder(initialBufferSize);
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.buffer.setLength(0);
        blackhole.consume(state.converter);
        blackhole.consume(state.event);
        blackhole.consume(state.messageText);
        blackhole.consume(state.buffer);
        state.converter.format(state.event, state.buffer);
        blackhole.consume(state.buffer.length());
        blackhole.consume(state.buffer.toString());
    }
}