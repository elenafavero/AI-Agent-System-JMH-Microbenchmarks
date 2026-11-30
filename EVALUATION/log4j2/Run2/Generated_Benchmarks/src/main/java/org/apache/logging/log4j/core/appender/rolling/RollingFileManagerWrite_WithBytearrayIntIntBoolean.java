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
public class RollingFileManagerWrite_WithBytearrayIntIntBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"256", "4096"})
        public int dataSize;

        @Param({"true", "false"})
        public boolean immediateFlush;

        public org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager;
        public byte[] data;
        public int offset;
        public int length;
        public java.nio.file.Path tempDirectory;
        public String fileName;
        public String filePattern;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public long observedFileSize;

        @Setup(Level.Iteration)
        public void setup() throws java.io.IOException {
            this.tempDirectory = java.nio.file.Files.createTempDirectory("jmh-rolling-file-manager-write");
            this.fileName = this.tempDirectory.resolve("active.log").toString();
            this.filePattern = this.tempDirectory.resolve("archived-%i.log").toString();
            this.data = new byte[this.dataSize + 32];
            for (int i = 0; i < this.data.length; i++) {
                this.data[i] = (byte) ('A' + (i % 26));
            }
            this.offset = 8;
            this.length = this.dataSize;
            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.manager = org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                    this.fileName,
                    this.filePattern,
                    true,
                    false,
                    org.apache.logging.log4j.core.appender.rolling.NoOpTriggeringPolicy.createPolicy(),
                    org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.createStrategy(
                            "7",
                            "1",
                            null,
                            null,
                            null,
                            false,
                            this.configuration),
                    null,
                    org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                            .withPattern("%m%n")
                            .withConfiguration(this.configuration)
                            .build(),
                    8192,
                    this.immediateFlush,
                    false,
                    null,
                    null,
                    null,
                    this.configuration);
            this.observedFileSize = this.manager.getFileSize();
        }

        @org.openjdk.jmh.annotations.TearDown(Level.Iteration)
        public void tearDown() throws java.io.IOException {
            if (this.manager != null) {
                this.observedFileSize = this.manager.getFileSize();
                this.manager.release();
                this.manager = null;
            }
            if (this.tempDirectory != null) {
                java.nio.file.Files.walkFileTree(this.tempDirectory, new java.nio.file.SimpleFileVisitor<java.nio.file.Path>() {
                    @Override
                    public java.nio.file.FileVisitResult visitFile(
                            final java.nio.file.Path file,
                            final java.nio.file.attribute.BasicFileAttributes attrs) throws java.io.IOException {
                        java.nio.file.Files.deleteIfExists(file);
                        return java.nio.file.FileVisitResult.CONTINUE;
                    }

                    @Override
                    public java.nio.file.FileVisitResult postVisitDirectory(
                            final java.nio.file.Path dir,
                            final java.io.IOException exc) throws java.io.IOException {
                        java.nio.file.Files.deleteIfExists(dir);
                        return java.nio.file.FileVisitResult.CONTINUE;
                    }
                });
                this.tempDirectory = null;
            }
        }
    }

    @Benchmark
    public void write(
            BenchmarkState state,
            org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.manager);
        blackhole.consume(state.data);
        blackhole.consume(state.offset);
        blackhole.consume(state.length);
        blackhole.consume(state.immediateFlush);
        state.manager.write(state.data, state.offset, state.length, state.immediateFlush);
        state.observedFileSize = state.manager.getFileSize();
        blackhole.consume(state.observedFileSize);
    }
}