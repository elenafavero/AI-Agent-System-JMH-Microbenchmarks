package org.apache.logging.log4j.core.config;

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
public class AppenderControlCallappender_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"16", "128"})
        public int messageSize;

        @Param({"100", "1000"})
        public int contextEntryCount;

        public org.apache.logging.log4j.core.config.AppenderControl control;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.String loggerName;
        public java.lang.String messageText;
        public java.util.Map<java.lang.String, java.lang.String> contextDataMap;
        public org.apache.logging.log4j.message.Message message;
        public org.apache.logging.log4j.core.Appender appender;

        @Setup(Level.Trial)
        public void setup() {
            this.loggerName = "benchmark.logger." + java.lang.Integer.toString(this.contextEntryCount);
            this.messageText = createMessageText(this.messageSize);
            this.contextDataMap = new java.util.HashMap<java.lang.String, java.lang.String>(this.contextEntryCount * 2);
            for (int i = 0; i < this.contextEntryCount; i++) {
                this.contextDataMap.put("key" + i, "value" + i);
            }
            this.message = new org.apache.logging.log4j.message.SimpleMessage(this.messageText);
            this.appender = new CountingAppender("benchmarkAppender");
            this.appender.start();
            this.control = new org.apache.logging.log4j.core.config.AppenderControl(
                    this.appender,
                    org.apache.logging.log4j.Level.TRACE,
                    null);
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLoggerFqcn(this.loggerName)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(this.message)
                    .setContextData(new org.apache.logging.log4j.util.SortedArrayStringMap(this.contextDataMap))
                    .setTimeMillis(java.lang.System.currentTimeMillis())
                    .build();
        }

        private java.lang.String createMessageText(int size) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder(size);
            while (builder.length() < size) {
                builder.append("log4j-benchmark-message-");
            }
            return builder.substring(0, size);
        }
    }

    @Benchmark
    public void callAppender(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.control);
        blackhole.consume(state.event);
        blackhole.consume(state.appender);
        blackhole.consume(state.message);
        blackhole.consume(state.contextDataMap);
        state.control.callAppender(state.event);
        blackhole.consume(((CountingAppender) state.appender).count);
    }

    public static final class CountingAppender extends org.apache.logging.log4j.core.appender.AbstractAppender {

        public long count;

        public CountingAppender(java.lang.String name) {
            super(name, null, null, true, org.apache.logging.log4j.core.config.Property.EMPTY_ARRAY);
        }

        @Override
        public void append(org.apache.logging.log4j.core.LogEvent event) {
            this.count += event.getContextData().size();
            this.count += event.getMessage().getFormattedMessage().length();
            this.count += event.getLevel().intLevel();
            this.count += event.getLoggerName().length();
        }
    }
}