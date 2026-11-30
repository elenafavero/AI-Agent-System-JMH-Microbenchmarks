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

        @Param({"8", "32"})
        public int keySpan;

        public org.apache.logging.log4j.core.lookup.Interpolator interpolator;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.String var;
        public java.util.Map<java.lang.String, java.lang.String> values;
        public java.lang.String loggerName;
        public java.lang.String messageText;
        public java.lang.String keySeed;

        @Setup
        public void setup() {
            values = new java.util.HashMap<java.lang.String, java.lang.String>();
            keySeed = "logeventStringSeed";
            for (int i = 0; i < entryCount; i++) {
                values.put(createKey(i), createValue(i));
            }

            interpolator = new org.apache.logging.log4j.core.lookup.Interpolator(
                    new org.apache.logging.log4j.core.lookup.MapLookup(values));

            loggerName = "benchmark.logger." + entryCount;
            messageText = createMessageText();

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(InterpolatorLookup_WithLogeventString.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(java.lang.Thread.currentThread().getName())
                    .setTimeMillis(System.currentTimeMillis())
                    .build();

            var = createKey(keySpan % entryCount);
        }

        private java.lang.String createKey(int index) {
            return "key-" + keySeed + '-' + index;
        }

        private java.lang.String createValue(int index) {
            return "value-" + loggerName + '-' + keySeed + '-' + index + '-' + entryCount;
        }

        private java.lang.String createMessageText() {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < keySpan; i++) {
                builder.append("message-");
                builder.append(i);
                builder.append('-');
                builder.append(keySeed);
                builder.append(' ');
            }
            return builder.toString();
        }
    }

    @Benchmark
    public void lookup(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.interpolator);
        blackhole.consume(state.event);
        blackhole.consume(state.var);
        java.lang.String result = state.interpolator.lookup(state.event, state.var);
        blackhole.consume(result);
    }
}