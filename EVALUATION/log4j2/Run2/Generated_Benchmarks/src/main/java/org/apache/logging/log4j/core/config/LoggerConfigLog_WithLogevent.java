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
public class LoggerConfigLog_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "128"})
        public int messageSize;

        public org.apache.logging.log4j.core.config.LoggerConfig loggerConfig;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String threadName;
        public String messageText;
        public org.apache.logging.log4j.message.Message message;
        public org.apache.logging.log4j.core.appender.NullAppender appender;

        @Setup(Level.Trial)
        public void setup() {
            loggerName = "benchmark.logger." + messageSize;
            threadName = java.lang.Thread.currentThread().getName();
            messageText = buildMessage(messageSize);
            message = new org.apache.logging.log4j.message.SimpleMessage(messageText);

            loggerConfig = new org.apache.logging.log4j.core.config.LoggerConfig(
                    loggerName,
                    org.apache.logging.log4j.Level.INFO,
                    true);

            appender = org.apache.logging.log4j.core.appender.NullAppender.createAppender("null-" + messageSize);
            appender.start();
            loggerConfig.addAppender(appender, org.apache.logging.log4j.Level.INFO, null);

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(org.apache.logging.log4j.core.config.LoggerConfig.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setThreadName(threadName)
                    .setMessage(message)
                    .build();
        }

        private String buildMessage(int size) {
            StringBuilder builder = new StringBuilder(size);
            while (builder.length() < size) {
                builder.append("logevent-benchmark-");
            }
            return builder.substring(0, size);
        }
    }

    @Benchmark
    public void log(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.loggerConfig);
        blackhole.consume(state.event);
        blackhole.consume(state.message);
        blackhole.consume(state.messageText);
        state.loggerConfig.log(state.event);
        blackhole.consume(state.appender);
    }
}