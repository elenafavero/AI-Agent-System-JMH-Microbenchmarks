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
public class RollingFileManagerRollover_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"8", "32"})
        public int payloadKiB;

        @Param({"2", "5"})
        public int maxArchives;

        public org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager;
        public byte[] buffer;
        public java.nio.ByteBuffer byteBuffer;
        public java.nio.file.Path tempDir;
        public java.nio.file.Path activeFile;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy policy;
        public org.apache.logging.log4j.core.appender.rolling.RolloverStrategy strategy;
        public String fileName;
        public String pattern;
        public int invocationCounter;

        @Setup
        public void setup() throws Exception {
            tempDir = java.nio.file.Files.createTempDirectory("jmh-rfm-rollover");
            activeFile = tempDir.resolve("active.log");
            fileName = activeFile.toString();
            pattern = tempDir.resolve("archive-%i.log").toString();

            buffer = new byte[payloadKiB * 1024];
            java.util.Arrays.fill(buffer, (byte) ('A' + (maxArchives % 26)));
            byteBuffer = java.nio.ByteBuffer.wrap(buffer);

            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(configuration)
                    .withPattern("%m%n")
                    .build();

            policy = org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy.createPolicy("1");
            strategy = org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.createStrategy(
                    java.lang.Integer.toString(maxArchives),
                    "1",
                    null,
                    null,
                    null,
                    false,
                    configuration);

            manager = org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                    fileName,
                    pattern,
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

            manager.initialize();
            manager.write(buffer, 0, buffer.length, false);
            manager.flush();
        }
    }

    @Benchmark
    public void rollover(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.invocationCounter++;
        blackhole.consume(state.invocationCounter);
        blackhole.consume(state.buffer);
        blackhole.consume(state.byteBuffer);
        blackhole.consume(state.fileName);
        blackhole.consume(state.pattern);
        blackhole.consume(state.activeFile);
        blackhole.consume(state.tempDir);
        blackhole.consume(state.layout);
        blackhole.consume(state.configuration);
        blackhole.consume(state.policy);
        blackhole.consume(state.strategy);
        blackhole.consume(state.manager);
        state.manager.write(state.buffer, 0, state.buffer.length, false);
        state.manager.flush();
        state.manager.rollover();
        blackhole.consume(state.manager.getFileName());
        blackhole.consume(state.manager.getFileSize());
        blackhole.consume(state.manager.getFileTime());
        blackhole.consume(state.manager.getPatternProcessor());
    }
}