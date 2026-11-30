package org.apache.logging.log4j.core.appender.rolling;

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

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class TimeBasedTriggeringPolicyIstriggeringevent_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "60"})
        public int intervalSeconds;

        @Param({"0", "1"})
        public int eventOffsetMillis;

        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.appender.rolling.RolloverStrategy strategy;
        public org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager;
        public org.apache.logging.log4j.core.appender.rolling.TimeBasedTriggeringPolicy policy;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.nio.file.Path tempDir;
        public String fileName;
        public String filePattern;
        public String loggerName;
        public String messageText;
        public long baseTimeMillis;

        @Setup(Level.Trial)
        public void setup() throws Exception {
            tempDir = java.nio.file.Files.createTempDirectory("jmh-tbtp");
            fileName = tempDir.resolve("active.log").toString();
            filePattern = tempDir.resolve("archive-%d{yyyy-MM-dd-HH-mm-ss}.log").toString();
            loggerName = "benchmark.logger";
            messageText = "benchmark-message";
            baseTimeMillis = System.currentTimeMillis();

            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(configuration)
                    .withPattern("%d %p %c{1.} %m%n")
                    .build();
            strategy = org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.newBuilder()
                    .withConfig(configuration)
                    .build();
            policy = org.apache.logging.log4j.core.appender.rolling.TimeBasedTriggeringPolicy.createPolicy(
                    Integer.toString(intervalSeconds),
                    "false");

            manager = org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                    fileName,
                    filePattern,
                    true,
                    false,
                    policy,
                    strategy,
                    null,
                    layout,
                    8192,
                    true,
                    false,
                    null,
                    null,
                    null,
                    configuration);
            policy.initialize(manager);

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setTimeMillis(baseTimeMillis + intervalSeconds * 1000L + eventOffsetMillis)
                    .build();
        }
    }

    @Benchmark
    public void isTriggeringEvent(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.policy);
        blackhole.consume(state.manager);
        blackhole.consume(state.event);
        boolean result = state.policy.isTriggeringEvent(state.event);
        blackhole.consume(result);
    }
}