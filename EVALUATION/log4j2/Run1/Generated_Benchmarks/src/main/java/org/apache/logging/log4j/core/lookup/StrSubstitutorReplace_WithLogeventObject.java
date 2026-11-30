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
public class StrSubstitutorReplace_WithLogeventObject {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"8", "32"})
        public int variableCount;

        @Param({"4", "16"})
        public int repetitions;

        public org.apache.logging.log4j.core.lookup.StrSubstitutor substitutor;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.Object source;
        public java.util.Map<java.lang.String, java.lang.String> values;
        public java.lang.String loggerName;
        public java.lang.String messageText;

        @Setup
        public void setup() {
            this.loggerName = "benchmark.logger." + java.lang.Integer.toString(this.variableCount);
            this.messageText = createMessageText(this.repetitions, this.variableCount);
            this.values = new java.util.HashMap<java.lang.String, java.lang.String>(this.variableCount * 2);
            for (int i = 0; i < this.variableCount; i++) {
                this.values.put("key" + i, "value-" + i + "-payload");
            }
            this.substitutor = new org.apache.logging.log4j.core.lookup.StrSubstitutor(this.values);
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLoggerFqcn(this.loggerName)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(this.messageText))
                    .setTimeMillis(java.lang.System.currentTimeMillis())
                    .build();
            this.source = new java.lang.StringBuilder(createTemplate(this.variableCount, this.repetitions));
        }

        private java.lang.String createTemplate(int variableCount, int repetitions) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder(variableCount * repetitions * 24);
            for (int r = 0; r < repetitions; r++) {
                builder.append("prefix-").append(r).append(':');
                for (int i = 0; i < variableCount; i++) {
                    builder.append("${key").append(i).append('}');
                    builder.append("-segment-").append(r).append('-').append(i).append(';');
                }
                builder.append("suffix-").append(r).append('|');
            }
            return builder.toString();
        }

        private java.lang.String createMessageText(int repetitions, int variableCount) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder(repetitions * variableCount * 8);
            for (int r = 0; r < repetitions; r++) {
                builder.append("event-").append(r).append('-').append(variableCount).append(' ');
            }
            return builder.toString();
        }
    }

    @Benchmark
    public void replace(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.event);
        blackhole.consume(state.source);
        java.lang.String result = state.substitutor.replace(state.event, state.source);
        blackhole.consume(result);
    }
}