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
public class RollingFileManagerWritetodestination_WithBytearrayIntInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"256", "4096"})
        public int dataSize;

        public org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager;
        public byte[] bytes;
        public int offset;
        public int length;
        public java.nio.file.Path tempDirectory;
        public String fileName;
        public String filePattern;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;

        @Setup(Level.Iteration)
        public void setup() throws java.io.IOException {
            tempDirectory = java.nio.file.Files.createTempDirectory("jmh-rolling-file-manager-writeToDestination");
            fileName = tempDirectory.resolve("active.log").toString();
            filePattern = tempDirectory.resolve("archived-%i.log").toString();
            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withPattern("%m%n")
                    .withConfiguration(configuration)
                    .build();
            manager = org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                    fileName,
                    filePattern,
                    true,
                    false,
                    org.apache.logging.log4j.core.appender.rolling.OnStartupTriggeringPolicy.createPolicy(1L),
                    org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.newBuilder()
                            .withConfig(configuration)
                            .build(),
                    null,
                    layout,
                    8192,
                    false,
                    false,
                    null,
                    null,
                    null,
                    configuration);
            bytes = new byte[dataSize + 16];
            for (int i = 0; i < bytes.length; i++) {
                bytes[i] = (byte) ('A' + (i % 26));
            }
            offset = 8;
            length = dataSize;
        }
    }

    @Benchmark
    public void writeToDestination(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.manager.writeToDestination(state.bytes, state.offset, state.length);
        blackhole.consume(state.manager);
        blackhole.consume(state.bytes);
        blackhole.consume(state.offset);
        blackhole.consume(state.length);
    }
}