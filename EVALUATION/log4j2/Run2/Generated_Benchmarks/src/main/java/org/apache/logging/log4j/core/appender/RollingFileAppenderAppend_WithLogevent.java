package org.apache.logging.log4j.core.appender;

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
public class RollingFileAppenderAppend_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int messageSize;

        @Param({"4096", "16384"})
        public int rolloverSize;

        public org.apache.logging.log4j.core.appender.RollingFileAppender appender;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.nio.file.Path tempDir;
        public java.lang.String loggerName;
        public java.lang.String threadName;
        public java.lang.String messageText;
        public org.apache.logging.log4j.Level level;

        @Setup(Level.Trial)
        public void setup() throws java.lang.Exception {
            tempDir = java.nio.file.Files.createTempDirectory("jmh-rolling-file-appender");
            loggerName = "benchmark.logger";
            threadName = java.lang.Thread.currentThread().getName();
            level = org.apache.logging.log4j.Level.INFO;

            char[] chars = new char[messageSize];
            java.util.Arrays.fill(chars, 'A');
            messageText = new java.lang.String(chars);

            java.nio.file.Path activeFile = tempDir.resolve("active.log");
            java.lang.String activeFileName = activeFile.toString();
            java.lang.String filePattern = tempDir.resolve("archived-%i.log").toString();

            org.apache.logging.log4j.core.config.Configuration configuration =
                    new org.apache.logging.log4j.core.config.DefaultConfiguration();

            org.apache.logging.log4j.core.layout.PatternLayout layout =
                    org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                            .withConfiguration(configuration)
                            .withPattern("%d %p %c %m%n")
                            .build();

            org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy policy =
                    org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy.createPolicy(
                            java.lang.String.valueOf(rolloverSize));

            org.apache.logging.log4j.core.appender.rolling.RolloverStrategy strategy =
                    org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.newBuilder()
                            .withConfig(configuration)
                            .withMax("2")
                            .build();

            appender = org.apache.logging.log4j.core.appender.RollingFileAppender.newBuilder()
                    .setName("benchmarkAppender")
                    .setConfiguration(configuration)
                    .withFileName(activeFileName)
                    .withFilePattern(filePattern)
                    .setLayout(layout)
                    .withPolicy(policy)
                    .withStrategy(strategy)
                    .build();
            appender.start();

            org.apache.logging.log4j.message.Message message =
                    new org.apache.logging.log4j.message.SimpleMessage(messageText);

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(RollingFileAppenderAppend_WithLogevent.class.getName())
                    .setLevel(level)
                    .setMessage(message)
                    .setThreadName(threadName)
                    .setTimeMillis(java.lang.System.currentTimeMillis())
                    .build();
        }
    }

    @Benchmark
    public void append(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.appender);
        blackhole.consume(state.event);
        state.appender.append(state.event);
        blackhole.consume(state.appender.getManager());
    }
}