package org.apache.logging.log4j.core.appender.rolling;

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

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class TimeBasedTriggeringPolicyInitialize_WithRollingfilemanager {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "60"})
        public int intervalSeconds;

        @Param({"false", "true"})
        public boolean modulate;

        @Param({"0", "2"})
        public int maxRandomDelaySeconds;

        public java.nio.ByteBuffer buffer;
        public java.io.File logFile;
        public java.io.File patternDir;
        public java.io.OutputStream outputStream;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.LoggerContext loggerContext;
        public RollingFileManager manager;
        public String fileName;
        public String pattern;
        public boolean append;
        public boolean createOnDemand;
        public boolean directWrite;
        public long fileTime;
        public long size;

        @Setup
        public void setup() throws java.lang.Exception {
            final java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("jmh-timebased-init");
            this.logFile = dir.resolve("active.log").toFile();
            this.patternDir = dir.resolve("archive").toFile();
            java.nio.file.Files.createDirectories(this.patternDir.toPath());

            this.fileName = this.logFile.getAbsolutePath();
            this.pattern = this.patternDir.getAbsolutePath() + java.io.File.separator + "app-%d{yyyy-MM-dd-HH-mm-ss}.log";
            this.append = true;
            this.createOnDemand = false;
            this.directWrite = false;
            this.fileTime = System.currentTimeMillis() - intervalSeconds * 1000L;
            this.size = Math.max(128L, intervalSeconds * 64L);

            final byte[] content = new byte[(int) this.size];
            for (int i = 0; i < content.length; i++) {
                content[i] = (byte) ('A' + (i % 26));
            }
            java.nio.file.Files.write(this.logFile.toPath(), content);

            this.outputStream = new java.io.FileOutputStream(this.logFile, this.append);
            this.buffer = java.nio.ByteBuffer.wrap(new byte[Math.max(1024, intervalSeconds * 64)]);
            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(this.configuration)
                    .withPattern("%m%n")
                    .build();
            this.loggerContext = new org.apache.logging.log4j.core.LoggerContext("jmh");

            this.manager = new RollingFileManager(
                    this.loggerContext,
                    this.fileName,
                    this.pattern,
                    this.outputStream,
                    this.append,
                    this.createOnDemand,
                    this.size,
                    this.fileTime,
                    null,
                    null,
                    null,
                    this.layout,
                    this.directWrite,
                    this.buffer);
        }
    }

    @Benchmark
    public void initialize(TimeBasedTriggeringPolicyInitialize_WithRollingfilemanager.BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        final TimeBasedTriggeringPolicy policy = TimeBasedTriggeringPolicy.newBuilder()
                .withInterval(state.intervalSeconds)
                .withModulate(state.modulate)
                .withMaxRandomDelay(state.maxRandomDelaySeconds)
                .build();
        blackhole.consume(policy);
        blackhole.consume(state.manager);
        blackhole.consume(state.manager.getPatternProcessor());
        blackhole.consume(state.manager.getFileTime());
        policy.initialize(state.manager);
        blackhole.consume(policy.getNextRolloverMillis());
        blackhole.consume(state.manager.getPatternProcessor());
        blackhole.consume(state.manager.isDirectWrite());
        blackhole.consume(state.manager.getFileName());
    }
}