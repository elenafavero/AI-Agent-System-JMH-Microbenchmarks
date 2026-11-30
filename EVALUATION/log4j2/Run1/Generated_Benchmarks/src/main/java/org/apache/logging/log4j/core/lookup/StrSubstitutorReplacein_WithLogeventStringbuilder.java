package org.apache.logging.log4j.core.lookup;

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
public class StrSubstitutorReplacein_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int variableCount;

        public org.apache.logging.log4j.core.lookup.StrSubstitutor substitutor;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder source;
        public java.util.Map<java.lang.String, java.lang.String> values;
        public java.lang.String eventMessageText;

        @Setup(Level.Trial)
        public void setupTrial() {
            values = new java.util.HashMap<java.lang.String, java.lang.String>();
            for (int i = 0; i < variableCount; i++) {
                values.put("key" + i, "value" + i + "_payload");
            }
            substitutor = new org.apache.logging.log4j.core.lookup.StrSubstitutor(values);
            eventMessageText = buildEventMessage(variableCount);
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("benchmarkLogger")
                    .setLoggerFqcn(StrSubstitutorReplacein_WithLogeventStringbuilder.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(eventMessageText))
                    .build();
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            source = new java.lang.StringBuilder(buildTemplate(variableCount));
        }

        private java.lang.String buildTemplate(int count) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < count; i++) {
                if (i > 0) {
                    builder.append('|');
                }
                builder.append("prefix");
                builder.append(i);
                builder.append("=${key");
                builder.append(i);
                builder.append("}");
                builder.append(":suffix");
                builder.append(i);
            }
            return builder.toString();
        }

        private java.lang.String buildEventMessage(int count) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < count; i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append("msg");
                builder.append(i);
            }
            return builder.toString();
        }
    }

    @Benchmark
    public void replaceIn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.substitutor);
        blackhole.consume(state.event);
        blackhole.consume(state.values);
        blackhole.consume(state.eventMessageText);
        blackhole.consume(state.source);
        boolean result = state.substitutor.replaceIn(state.event, state.source);
        blackhole.consume(result);
        blackhole.consume(state.source);
        blackhole.consume(state.source.toString());
    }
}