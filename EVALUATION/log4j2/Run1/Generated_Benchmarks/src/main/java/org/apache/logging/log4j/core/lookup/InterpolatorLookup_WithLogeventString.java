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
public class InterpolatorLookup_WithLogeventString {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"16", "64"})
        public int entryCount;

        @Param({"4", "16"})
        public int keyIndex;

        public org.apache.logging.log4j.core.lookup.Interpolator interpolator;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.String variable;
        public java.lang.String loggerName;
        public java.lang.String messageText;
        public java.util.Map<java.lang.String, java.lang.String> values;

        @Setup
        public void setup() {
            this.loggerName = "benchmark.logger." + java.lang.Integer.toString(this.entryCount);
            this.messageText = buildMessageText(this.entryCount);
            this.values = new java.util.HashMap<java.lang.String, java.lang.String>(this.entryCount * 2);
            for (int i = 0; i < this.entryCount; i++) {
                this.values.put("key" + i, buildValue(i, this.entryCount));
            }
            this.interpolator = new org.apache.logging.log4j.core.lookup.Interpolator(
                    new org.apache.logging.log4j.core.lookup.MapLookup(this.values));
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLoggerFqcn(this.loggerName)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(this.messageText))
                    .setTimeMillis(java.lang.System.currentTimeMillis())
                    .build();
            this.variable = "key" + java.lang.Integer.toString(this.keyIndex % this.entryCount);
        }

        private java.lang.String buildMessageText(int size) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder(size * 12);
            for (int i = 0; i < size; i++) {
                builder.append("segment-").append(i).append('-');
            }
            return builder.toString();
        }

        private java.lang.String buildValue(int index, int size) {
            return "value-" + index + "-payload-" + size;
        }
    }

    @Benchmark
    public void lookup(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.variable);
        blackhole.consume(state.event);
        java.lang.String result = state.interpolator.lookup(state.event, state.variable);
        blackhole.consume(result);
    }
}