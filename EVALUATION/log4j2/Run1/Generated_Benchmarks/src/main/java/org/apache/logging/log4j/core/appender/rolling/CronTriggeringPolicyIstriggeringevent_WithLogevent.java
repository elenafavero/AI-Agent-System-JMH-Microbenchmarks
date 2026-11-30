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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class CronTriggeringPolicyIstriggeringevent_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"0 0 0 * * ?", "0 0/5 * * * ?"})
        public String schedule;

        @Param({"true", "false"})
        public boolean checkOnStartup;

        @Param({"1", "60000"})
        public long eventTimeOffsetMillis;

        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.appender.rolling.RolloverStrategy strategy;
        public org.apache.logging.log4j.core.appender.rolling.CronTriggeringPolicy policy;
        public org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.nio.file.Path tempDir;
        public String fileName;
        public String filePattern;
        public String loggerName;
        public String messageText;
        public long baseTimeMillis;
        public String loggerFqcn;

        @Setup(Level.Trial)
        public void setup() throws Exception {
            this.tempDir = java.nio.file.Files.createTempDirectory("jmh-ctp");
            this.fileName = this.tempDir.resolve("active.log").toString();
            this.filePattern = this.tempDir.resolve("archive-%d{yyyy-MM-dd-HH-mm-ss}.log").toString();
            this.loggerName = "benchmark.logger";
            this.loggerFqcn = CronTriggeringPolicyIstriggeringevent_WithLogevent.class.getName();
            this.messageText = "benchmark-message";
            this.baseTimeMillis = System.currentTimeMillis();

            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(this.configuration)
                    .withPattern("%d %p %c{1.} %m%n")
                    .build();
            this.strategy = org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.newBuilder()
                    .withConfig(this.configuration)
                    .build();
            this.policy = org.apache.logging.log4j.core.appender.rolling.CronTriggeringPolicy.createPolicy(
                    this.configuration,
                    java.lang.Boolean.toString(this.checkOnStartup),
                    this.schedule);
            this.manager = org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                    this.fileName,
                    this.filePattern,
                    true,
                    false,
                    this.policy,
                    this.strategy,
                    null,
                    this.layout,
                    8192,
                    true,
                    false,
                    null,
                    null,
                    null,
                    this.configuration);
            this.policy.initialize(this.manager);
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLoggerFqcn(this.loggerFqcn)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(this.messageText))
                    .setTimeMillis(this.baseTimeMillis + this.eventTimeOffsetMillis)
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