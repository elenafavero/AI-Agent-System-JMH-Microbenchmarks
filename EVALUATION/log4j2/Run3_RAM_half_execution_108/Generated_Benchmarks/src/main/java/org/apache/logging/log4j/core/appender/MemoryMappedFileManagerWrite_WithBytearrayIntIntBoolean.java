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
@Fork(value = 3, jvmArgsAppend = "--add-opens=java.base/java.nio=ALL-UNNAMED")
@Threads(1)
public class MemoryMappedFileManagerWrite_WithBytearrayIntIntBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"4096", "65536"})
        public int length;

        @Param({"false", "true"})
        public boolean immediateFlush;

        public byte[] bytes;
        public int offset;
        public int writeLength;
        public java.nio.file.Path path;
        public MemoryMappedFileManager manager;
        public int regionLength;

        @Setup(Level.Trial)
        public void setup() throws java.io.IOException {
            this.regionLength = 1024;
            this.offset = 1;
            this.writeLength = length;
            this.bytes = new byte[this.writeLength + this.offset + 32];
            for (int i = 0; i < this.bytes.length; i++) {
                this.bytes[i] = (byte) (i * 31 + 7);
            }
            this.path = java.nio.file.Files.createTempFile("jmh-mmap-write-", ".log");
            this.manager = MemoryMappedFileManager.getFileManager(
                    this.path.toString(),
                    false,
                    this.immediateFlush,
                    this.regionLength,
                    null,
                    null);
        }
    }

    @Benchmark
    public void write(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.manager);
        blackhole.consume(state.bytes);
        blackhole.consume(state.offset);
        blackhole.consume(state.writeLength);
        blackhole.consume(state.immediateFlush);
        state.manager.write(state.bytes, state.offset, state.writeLength, state.immediateFlush);
        blackhole.consume(state.path);
    }
}