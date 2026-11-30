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
public class OutputStreamManagerFlush_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "4096"})
        public int bufferSize;

        @Param({"64", "1024", "8192"})
        public int payloadSize;

        @Param({"1", "4", "16"})
        public int writesBeforeFlush;

        public org.apache.logging.log4j.core.appender.OutputStreamManager manager;
        public CountingOutputStream outputStream;
        public byte[] payload;
        public String streamName;
        public int writeOffset;
        public int writeLength;

        @Setup(Level.Trial)
        public void setup() {
            outputStream = new CountingOutputStream();
            streamName = "benchmark-stream-" + bufferSize + "-" + payloadSize + "-" + writesBeforeFlush;
            payload = new byte[payloadSize];
            for (int i = 0; i < payload.length; i++) {
                payload[i] = (byte) ('A' + (i % 26));
            }
            writeOffset = 0;
            writeLength = payload.length;
            manager = new org.apache.logging.log4j.core.appender.OutputStreamManager(
                    outputStream,
                    streamName,
                    null,
                    false,
                    bufferSize);
        }
    }

    public static final class CountingOutputStream extends java.io.OutputStream {
        public long totalBytesWritten;
        public long flushCount;
        public long checksum;

        @Override
        public void write(final int b) {
            totalBytesWritten++;
            checksum += (b & 0xFF);
        }

        @Override
        public void write(final byte[] b, final int off, final int len) {
            totalBytesWritten += len;
            long localChecksum = checksum;
            for (int i = off; i < off + len; i++) {
                localChecksum += (b[i] & 0xFF);
            }
            checksum = localChecksum;
        }

        @Override
        public void flush() {
            flushCount++;
            checksum ^= (flushCount + (totalBytesWritten << 1));
        }
    }

    @Benchmark
    public void flush(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.writesBeforeFlush; i++) {
            state.manager.write(state.payload, state.writeOffset, state.writeLength, false);
        }
        state.manager.flush();
        blackhole.consume(state.manager);
        blackhole.consume(state.outputStream);
        blackhole.consume(state.outputStream.totalBytesWritten);
        blackhole.consume(state.outputStream.flushCount);
        blackhole.consume(state.outputStream.checksum);
        blackhole.consume(state.payload);
        blackhole.consume(state.streamName);
        blackhole.consume(state.writeOffset);
        blackhole.consume(state.writeLength);
        blackhole.consume(state.writesBeforeFlush);
    }
}