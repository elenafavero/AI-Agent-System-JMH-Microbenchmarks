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
public class LoggerConfigLog_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int messageSize;

        @Param({"1", "8"})
        public int appenderCount;

        public LoggerConfig loggerConfig;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String messageText;

        @Setup
        public void setup() {
            this.loggerName = "benchmark.logger." + this.appenderCount + "." + this.messageSize;
            this.messageText = createMessageText(this.messageSize);
            this.loggerConfig = new LoggerConfig(this.loggerName, org.apache.logging.log4j.Level.INFO, true);
            for (int i = 0; i < this.appenderCount; i++) {
                org.apache.logging.log4j.core.appender.NullAppender appender =
                        org.apache.logging.log4j.core.appender.NullAppender.createAppender("benchmark-appender-" + i);
                appender.start();
                this.loggerConfig.addAppender(appender, org.apache.logging.log4j.Level.INFO, null);
            }
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLoggerFqcn(LoggerConfigLog_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(this.messageText))
                    .build();
        }

        private String createMessageText(int size) {
            StringBuilder builder = new StringBuilder(size);
            while (builder.length() < size) {
                builder.append("logevent-benchmark-payload-");
            }
            return builder.substring(0, size);
        }
    }

    @Benchmark
    public void log(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        LoggerConfig loggerConfig = state.loggerConfig;
        org.apache.logging.log4j.core.LogEvent event = state.event;
        blackhole.consume(loggerConfig);
        blackhole.consume(event);
        loggerConfig.log(event);
    }
}