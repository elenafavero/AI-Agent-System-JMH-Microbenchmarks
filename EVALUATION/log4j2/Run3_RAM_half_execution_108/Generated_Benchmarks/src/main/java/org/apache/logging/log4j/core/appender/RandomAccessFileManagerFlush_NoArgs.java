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
public class RandomAccessFileManagerFlush_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"4096", "65536"})
        public int bufferSize;

        @Param({"1024", "8192"})
        public int payloadSize;

        @Param({"4", "32"})
        public int writesBeforeFlush;

        public byte[] payload;
        public java.io.File file;
        public java.io.RandomAccessFile randomAccessFile;
        public java.io.OutputStream outputStream;
        public org.apache.logging.log4j.core.appender.RandomAccessFileManager manager;
        public long totalBytesWritten;
        public int writeSeed;

        @Setup(Level.Trial)
        public void setupTrial() throws java.io.IOException {
            payload = new byte[payloadSize];
            for (int i = 0; i < payload.length; i++) {
                payload[i] = (byte) ('A' + (i % 26));
            }

            file = java.io.File.createTempFile("RandomAccessFileManagerFlush_NoArgs_", ".log");
            file.deleteOnExit();
            randomAccessFile = new java.io.RandomAccessFile(file, "rw");
            outputStream = new java.io.OutputStream() {
                @Override
                public void write(final int b) throws java.io.IOException {
                    randomAccessFile.write(b);
                }

                @Override
                public void write(final byte[] b, final int off, final int len) throws java.io.IOException {
                    randomAccessFile.write(b, off, len);
                }

                @Override
                public void flush() throws java.io.IOException {
                    randomAccessFile.getChannel().force(false);
                }

                @Override
                public void close() throws java.io.IOException {
                    randomAccessFile.close();
                }
            };
            manager = new org.apache.logging.log4j.core.appender.RandomAccessFileManager(
                    null,
                    randomAccessFile,
                    file.getAbsolutePath(),
                    outputStream,
                    bufferSize,
                    null,
                    null,
                    false);
            totalBytesWritten = 0L;
            writeSeed = 0;
        }

        @Setup(Level.Iteration)
        public void setupIteration() throws java.io.IOException {
            randomAccessFile.setLength(0L);
            randomAccessFile.seek(0L);
            totalBytesWritten = 0L;
            writeSeed = 0;
            for (int i = 0; i < writesBeforeFlush; i++) {
                payload[0] = (byte) ('A' + ((writeSeed + i) % 26));
                manager.write(payload, 0, payload.length, false);
                totalBytesWritten += payload.length;
            }
            writeSeed += writesBeforeFlush;
        }

        @org.openjdk.jmh.annotations.TearDown(Level.Trial)
        public void tearDownTrial() throws java.io.IOException {
            if (manager != null) {
                manager.close();
            } else {
                if (outputStream != null) {
                    outputStream.close();
                } else if (randomAccessFile != null) {
                    randomAccessFile.close();
                }
            }
            if (file != null) {
                file.delete();
            }
        }
    }

    @Benchmark
    public void flush(final BenchmarkState state, final org.openjdk.jmh.infra.Blackhole blackhole) throws java.io.IOException {
        state.manager.flush();
        blackhole.consume(state.manager);
        blackhole.consume(state.outputStream);
        blackhole.consume(state.payload);
        blackhole.consume(state.totalBytesWritten);
        state.payload[0] = (byte) ('A' + (state.writeSeed % 26));
        state.manager.write(state.payload, 0, state.payload.length, false);
        state.totalBytesWritten += state.payload.length;
        state.writeSeed++;
        blackhole.consume(state.writeSeed);
    }
}