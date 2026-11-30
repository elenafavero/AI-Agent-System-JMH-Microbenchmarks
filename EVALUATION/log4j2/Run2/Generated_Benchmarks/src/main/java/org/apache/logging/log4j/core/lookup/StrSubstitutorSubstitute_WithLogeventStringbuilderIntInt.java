package org.apache.logging.log4j.core.lookup;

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
public class StrSubstitutorSubstitute_WithLogeventStringbuilderIntInt {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"8", "32"})
        public int variableCount;

        @Param({"4", "16"})
        public int repetitions;

        public org.apache.logging.log4j.core.lookup.StrSubstitutor substitutor;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.String template;
        public java.lang.StringBuilder buffer;
        public int offset;
        public int length;
        public java.util.Map<java.lang.String, java.lang.String> values;
        public java.lang.String loggerName;
        public java.lang.String threadName;
        public java.lang.String messageText;

        @Setup
        public void setup() {
            values = new java.util.HashMap<java.lang.String, java.lang.String>();
            for (int i = 0; i < variableCount; i++) {
                values.put("key" + i, createValue(i));
            }

            substitutor = new org.apache.logging.log4j.core.lookup.StrSubstitutor(
                    new org.apache.logging.log4j.core.lookup.MapLookup(values));

            loggerName = "benchmark.logger";
            threadName = java.lang.Thread.currentThread().getName();
            messageText = createMessageText();

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(StrSubstitutorSubstitute_WithLogeventStringbuilderIntInt.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(threadName)
                    .setTimeMillis(System.currentTimeMillis())
                    .build();

            template = createTemplate();
            offset = 0;
            length = template.length();
            buffer = new java.lang.StringBuilder(template);
        }

        private java.lang.String createTemplate() {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int r = 0; r < repetitions; r++) {
                for (int i = 0; i < variableCount; i++) {
                    builder.append("prefix-");
                    builder.append(r);
                    builder.append('-');
                    builder.append(i);
                    builder.append('=');
                    builder.append("${key");
                    builder.append(i);
                    builder.append("};");
                }
                builder.append("event=${key0}|");
            }
            return builder.toString();
        }

        private java.lang.String createMessageText() {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < variableCount; i++) {
                builder.append("message-");
                builder.append(i);
                builder.append('-');
            }
            return builder.toString();
        }

        private java.lang.String createValue(int index) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            builder.append("value-");
            builder.append(index);
            builder.append('-');
            for (int i = 0; i < repetitions; i++) {
                builder.append("segment");
                builder.append(i);
            }
            return builder.toString();
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.StringBuilder workingBuffer = new java.lang.StringBuilder(state.template);
        blackhole.consume(workingBuffer);
        boolean result = state.substitutor.substitute(state.event, workingBuffer, state.offset, state.length);
        blackhole.consume(result);
        blackhole.consume(workingBuffer);
        blackhole.consume(workingBuffer.toString());
    }
}