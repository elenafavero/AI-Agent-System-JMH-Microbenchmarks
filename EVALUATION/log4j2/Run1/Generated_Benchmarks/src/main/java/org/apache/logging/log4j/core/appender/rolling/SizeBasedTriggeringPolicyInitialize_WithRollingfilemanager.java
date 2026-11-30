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
public class SizeBasedTriggeringPolicyInitialize_WithRollingfilemanager {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1024", "1048576"})
        public long maxFileSize;

        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.appender.rolling.RolloverStrategy strategy;
        public java.nio.file.Path tempDir;
        public String fileName;
        public String filePattern;
        public String maxFileSizeText;
        public boolean append;
        public boolean immediateFlush;
        public boolean createOnDemand;
        public int bufferSize;
        public org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager;
        public org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy neutralPolicy;

        @Setup(Level.Trial)
        public void setup() throws Exception {
            this.tempDir = java.nio.file.Files.createTempDirectory("jmh-sbtp-init");
            this.append = true;
            this.immediateFlush = true;
            this.createOnDemand = false;
            this.bufferSize = 8192;
            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(this.configuration)
                    .withPattern("%d %p %c{1.} %m%n")
                    .build();
            this.strategy = org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.newBuilder()
                    .withConfig(this.configuration)
                    .build();
            this.fileName = this.tempDir.resolve("active.log").toString();
            this.filePattern = this.tempDir.resolve("archive-%d{yyyy-MM-dd}-%i.log").toString();
            this.neutralPolicy = org.apache.logging.log4j.core.appender.rolling.NoOpTriggeringPolicy.createPolicy();
            this.manager = org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                    this.fileName,
                    this.filePattern,
                    this.append,
                    false,
                    this.neutralPolicy,
                    this.strategy,
                    null,
                    this.layout,
                    this.bufferSize,
                    this.immediateFlush,
                    this.createOnDemand,
                    null,
                    null,
                    null,
                    this.configuration);
            if (this.manager == null) {
                throw new IllegalStateException("RollingFileManager was not created");
            }
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            this.maxFileSizeText = java.lang.Long.toString(this.maxFileSize);
            this.manager.setTriggeringPolicy(this.neutralPolicy);
        }
    }

    @Benchmark
    public void benchmarkInitialize(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy policy =
                org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy.createPolicy(
                        state.maxFileSizeText);

        blackhole.consume(policy);
        blackhole.consume(state.manager);
        blackhole.consume(state.manager.getTriggeringPolicy());
        blackhole.consume(state.manager.getFileName());
        blackhole.consume(state.manager.getPatternProcessor());
        blackhole.consume(policy.getMaxFileSize());
        blackhole.consume(policy.toString());

        policy.initialize(state.manager);

        state.manager.setTriggeringPolicy(policy);

        blackhole.consume(state.manager.getTriggeringPolicy());
        blackhole.consume(policy.getMaxFileSize());
        blackhole.consume(policy.toString());
        blackhole.consume(state.manager.getPatternProcessor());
    }
}