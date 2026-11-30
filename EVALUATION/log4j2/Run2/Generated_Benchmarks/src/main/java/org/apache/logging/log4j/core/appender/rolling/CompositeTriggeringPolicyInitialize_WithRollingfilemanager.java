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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class CompositeTriggeringPolicyInitialize_WithRollingfilemanager {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "2", "8", "32"})
        public int policyCount;

        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.LoggerContext loggerContext;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public boolean append;
        public long fileTime;
        public long size;
        public String fileName;
        public String pattern;
        public java.io.OutputStream outputStream;
        public java.nio.ByteBuffer buffer;
        public byte[] fileContent;
        public org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager;
        public org.apache.logging.log4j.core.appender.rolling.CompositeTriggeringPolicy compositePolicy;
        public org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[] policies;

        @Setup
        public void setup() throws java.lang.Exception {
            this.append = true;
            this.fileTime = System.currentTimeMillis() - 60_000L;
            this.size = 4096L;

            this.fileContent = new byte[(int) this.size];
            for (int i = 0; i < this.fileContent.length; i++) {
                this.fileContent[i] = (byte) ('A' + (i % 26));
            }

            final java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("jmh-composite-triggering");
            final java.io.File logFile = dir.resolve("active.log").toFile();
            final java.io.File patternDir = dir.resolve("archive").toFile();
            java.nio.file.Files.createDirectories(patternDir.toPath());
            java.nio.file.Files.write(logFile.toPath(), this.fileContent);

            this.fileName = logFile.getAbsolutePath();
            this.pattern = patternDir.getAbsolutePath() + java.io.File.separator + "app-%d{yyyy-MM-dd-HH-mm-ss}-%i.log.gz";
            this.outputStream = new java.io.ByteArrayOutputStream((int) this.size);
            this.buffer = java.nio.ByteBuffer.wrap(this.fileContent.clone());
            this.loggerContext = new org.apache.logging.log4j.core.LoggerContext("jmh");
            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(this.configuration)
                    .withPattern("%d %p %c [%t] %m%n")
                    .build();

            this.policies = new org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[this.policyCount];
            for (int i = 0; i < this.policyCount; i++) {
                if ((i & 1) == 0) {
                    this.policies[i] = org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy.createPolicy((1 + i) + " KB");
                } else {
                    this.policies[i] = org.apache.logging.log4j.core.appender.rolling.TimeBasedTriggeringPolicy.newBuilder()
                            .withInterval(i + 1)
                            .withModulate(false)
                            .withMaxRandomDelay(i)
                            .build();
                }
            }

            this.compositePolicy =
                    org.apache.logging.log4j.core.appender.rolling.CompositeTriggeringPolicy.createPolicy(this.policies);

            this.manager = new org.apache.logging.log4j.core.appender.rolling.RollingFileManager(
                    this.loggerContext,
                    this.fileName,
                    this.pattern,
                    this.outputStream,
                    this.append,
                    false,
                    this.size,
                    this.fileTime,
                    this.compositePolicy,
                    null,
                    null,
                    this.layout,
                    true,
                    this.buffer
            );
        }
    }

    @Benchmark
    public void initialize(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.manager);
        blackhole.consume(state.compositePolicy);

        final org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[] triggeringPolicies =
                state.compositePolicy.getTriggeringPolicies();
        blackhole.consume(triggeringPolicies);

        state.compositePolicy.initialize(state.manager);

        for (org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy triggeringPolicy : triggeringPolicies) {
            blackhole.consume(triggeringPolicy);
            if (triggeringPolicy instanceof org.apache.logging.log4j.core.appender.rolling.TimeBasedTriggeringPolicy) {
                blackhole.consume(((org.apache.logging.log4j.core.appender.rolling.TimeBasedTriggeringPolicy) triggeringPolicy).getNextRolloverMillis());
            } else if (triggeringPolicy instanceof org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy) {
                blackhole.consume(((org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy) triggeringPolicy).getMaxFileSize());
            }
        }
    }
}