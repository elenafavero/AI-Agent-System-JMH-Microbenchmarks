package org.apache.logging.log4j.core.config;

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
public class LoggerConfigCallappenders_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "8"})
        public int appenderCount;

        @Param({"32", "256"})
        public int messageSize;

        public org.apache.logging.log4j.core.config.LoggerConfig loggerConfig;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String messageText;

        @Setup
        public void setup() {
            this.loggerName = "benchmark.logger.callappenders." + this.appenderCount + "." + this.messageSize;
            this.messageText = createMessageText();
            this.loggerConfig = new org.apache.logging.log4j.core.config.LoggerConfig(
                    this.loggerName,
                    org.apache.logging.log4j.Level.INFO,
                    true);
            for (int i = 0; i < this.appenderCount; i++) {
                org.apache.logging.log4j.core.appender.NullAppender appender =
                        org.apache.logging.log4j.core.appender.NullAppender.createAppender(
                                "benchmark-null-appender-" + this.appenderCount + "-" + i);
                appender.start();
                this.loggerConfig.addAppender(appender, org.apache.logging.log4j.Level.INFO, null);
            }
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLoggerFqcn(LoggerConfigCallappenders_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(this.messageText))
                    .build();
        }

        private String createMessageText() {
            StringBuilder builder = new StringBuilder(this.messageSize);
            while (builder.length() < this.messageSize) {
                builder.append("callAppenders-payload-");
            }
            return builder.substring(0, this.messageSize);
        }
    }

    @Benchmark
    public void callAppenders(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.config.LoggerConfig loggerConfig = state.loggerConfig;
        org.apache.logging.log4j.core.LogEvent event = state.event;
        blackhole.consume(loggerConfig);
        blackhole.consume(event);
        loggerConfig.callAppenders(event);
        blackhole.consume(state.messageText);
        blackhole.consume(state.loggerName);
    }
}