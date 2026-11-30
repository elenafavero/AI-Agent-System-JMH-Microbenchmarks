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
public class StyleConverterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"32", "256"})
        public int messageLength;

        @Param({"64", "512"})
        public int initialBufferSize;

        public org.apache.logging.log4j.core.pattern.StyleConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder stringBuilder;
        public java.lang.String messageText;
        public java.lang.String[] options;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public java.lang.String loggerName;
        public java.lang.String loggerFqcn;
        public java.lang.String threadName;
        public long timeMillis;

        @Setup
        public void setup() {
            this.configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
            this.messageText = createMessage(this.messageLength);
            this.options = new java.lang.String[] {"%m %level %logger", "red,bold", "disableAnsi=false"};
            this.converter = org.apache.logging.log4j.core.pattern.StyleConverter.newInstance(this.configuration, this.options);
            this.loggerName = "benchmark.logger";
            this.loggerFqcn = StyleConverterFormat_WithLogeventStringbuilder.class.getName();
            this.threadName = java.lang.Thread.currentThread().getName();
            this.timeMillis = java.lang.System.currentTimeMillis();
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLoggerFqcn(this.loggerFqcn)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(this.messageText))
                    .setThreadName(this.threadName)
                    .setTimeMillis(this.timeMillis)
                    .build();
            this.stringBuilder = new java.lang.StringBuilder(this.initialBufferSize);
        }

        private java.lang.String createMessage(int length) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder(length);
            while (builder.length() < length) {
                builder.append("log-event-payload-");
            }
            builder.setLength(length);
            return builder.toString();
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.pattern.StyleConverter currentConverter = state.converter;
        org.apache.logging.log4j.core.LogEvent currentEvent = state.event;
        java.lang.StringBuilder target = state.stringBuilder;
        target.setLength(0);
        blackhole.consume(currentConverter);
        blackhole.consume(currentEvent);
        blackhole.consume(target);
        currentConverter.format(currentEvent, target);
        blackhole.consume(target.length());
        blackhole.consume(target.toString());
    }
}