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
public class FileManagerWrite_WithBytearrayIntIntBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"256", "4096"})
        public int payloadSize;

        @Param({"true", "false"})
        public boolean immediateFlush;

        public org.apache.logging.log4j.core.appender.FileManager fileManager;
        public byte[] bytes;
        public int offset;
        public int length;
        public boolean append;
        public boolean locking;
        public boolean bufferedIo;
        public boolean createOnDemand;
        public String advertiseUri;
        public String filePermissions;
        public String fileOwner;
        public String fileGroup;
        public java.nio.file.Path filePath;

        @Setup(Level.Trial)
        public void setup() throws java.lang.Exception {
            append = true;
            locking = false;
            bufferedIo = false;
            createOnDemand = false;
            advertiseUri = "benchmark://filemanager/write";
            filePermissions = null;
            fileOwner = null;
            fileGroup = null;
            filePath = java.nio.file.Files.createTempFile("jmh-filemanager-write-", ".log");
            org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout =
                    org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                            .withPattern("%m%n")
                            .build();
            fileManager = org.apache.logging.log4j.core.appender.FileManager.getFileManager(
                    filePath.toString(),
                    append,
                    locking,
                    bufferedIo,
                    createOnDemand,
                    advertiseUri,
                    layout,
                    8192,
                    filePermissions,
                    fileOwner,
                    fileGroup,
                    null);
            bytes = new byte[payloadSize + 32];
            for (int i = 0; i < bytes.length; i++) {
                bytes[i] = (byte) ('A' + (i % 26));
            }
            offset = 8;
            length = payloadSize;
        }
    }

    @Benchmark
    public void write(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.fileManager);
        blackhole.consume(state.bytes);
        blackhole.consume(state.offset);
        blackhole.consume(state.length);
        blackhole.consume(state.immediateFlush);
        state.fileManager.write(state.bytes, state.offset, state.length, state.immediateFlush);
        blackhole.consume(state.filePath);
    }
}