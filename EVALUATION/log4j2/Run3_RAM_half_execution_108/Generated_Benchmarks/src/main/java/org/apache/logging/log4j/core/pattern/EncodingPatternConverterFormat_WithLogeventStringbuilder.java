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
public class EncodingPatternConverterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"64", "256"})
        public int messageSize;

        @Param({"HTML", "JSON"})
        public java.lang.String escapeFormat;

        public org.apache.logging.log4j.core.pattern.EncodingPatternConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder stringBuilder;
        public java.lang.String loggerName;
        public java.lang.String threadName;
        public java.lang.String messageText;
        public long timestamp;
        public java.lang.String pattern;
        public java.lang.String fqcn;

        @Setup
        public void setup() {
            loggerName = "benchmark.logger.EncodingPatternConverter";
            threadName = java.lang.Thread.currentThread().getName();
            timestamp = java.lang.System.currentTimeMillis();
            fqcn = EncodingPatternConverterFormat_WithLogeventStringbuilder.class.getName();
            messageText = buildMessage(messageSize);
            pattern = "%d %p %c %m %X{userId} %X{requestId}";

            converter = org.apache.logging.log4j.core.pattern.EncodingPatternConverter.newInstance(
                    null,
                    new java.lang.String[] {pattern, escapeFormat});

            java.util.Map<java.lang.String, java.lang.String> contextValues = new java.util.HashMap<>();
            contextValues.put("userId", "user-" + messageSize);
            contextValues.put("requestId", "request-" + (messageSize * 31));

            org.apache.logging.log4j.util.StringMap contextData =
                    org.apache.logging.log4j.core.impl.ContextDataFactory.createContextData(contextValues.size());
            for (java.util.Map.Entry<java.lang.String, java.lang.String> entry : contextValues.entrySet()) {
                contextData.putValue(entry.getKey(), entry.getValue());
            }

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(fqcn)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(threadName)
                    .setTimeMillis(timestamp)
                    .setContextData(contextData)
                    .build();

            stringBuilder = new java.lang.StringBuilder(messageSize * 4);
        }

        private java.lang.String buildMessage(int size) {
            java.lang.String seed = "Message <tag> \"quoted\" 'single' & slash/ newline\n carriage\r tab\t unicode-\u20AC ";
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
        java.lang.StringBuilder buffer = state.stringBuilder;
        buffer.setLength(0);
        blackhole.consume(buffer);
        blackhole.consume(state.event);
        blackhole.consume(state.converter);
        state.converter.format(state.event, buffer);
        blackhole.consume(buffer);
        blackhole.consume(buffer.length());
        blackhole.consume(buffer.toString());
    }
}