package org.apache.logging.log4j.core.layout;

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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class StringBuilderEncoderEncode_WithStringbuilderBytebufferdestination {

    @Param({"128", "1024"})
    public int sourceLength;

    @Param({"256", "2048"})
    public int destinationBufferSize;

    public org.apache.logging.log4j.core.layout.StringBuilderEncoder encoder;
    public java.lang.StringBuilder source;
    public BenchmarkByteBufferDestination destination;
    public java.nio.charset.Charset charset;

    @Setup(Level.Trial)
    public void setUp() {
        charset = java.nio.charset.StandardCharsets.UTF_8;
        encoder = new org.apache.logging.log4j.core.layout.StringBuilderEncoder(charset, 128, 512);
        source = new java.lang.StringBuilder(sourceLength);
        for (int i = 0; i < sourceLength; i++) {
            source.append((char) ('a' + (i % 26)));
        }
        destination = new BenchmarkByteBufferDestination(destinationBufferSize, sourceLength * 4 + destinationBufferSize);
    }

    @Setup(Level.Invocation)
    public void setUpInvocation() {
        source.setLength(0);
        for (int i = 0; i < sourceLength; i++) {
            source.append((char) ('a' + (i % 26)));
        }
        destination.reset();
    }

    @Benchmark
    public void encode(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(source);
        blackhole.consume(destination);
        blackhole.consume(encoder);
        encoder.encode(source, destination);
        blackhole.consume(destination.buffer);
        blackhole.consume(destination.drained);
        blackhole.consume(destination.totalBytesWritten);
        blackhole.consume(destination.drainCount);
    }

    public static class BenchmarkByteBufferDestination implements org.apache.logging.log4j.core.layout.ByteBufferDestination {
        public final java.nio.ByteBuffer buffer;
        public final java.nio.ByteBuffer drained;
        public int totalBytesWritten;
        public int drainCount;

        public BenchmarkByteBufferDestination(int bufferSize, int destinationSize) {
            this.buffer = java.nio.ByteBuffer.wrap(new byte[bufferSize]);
            this.drained = java.nio.ByteBuffer.wrap(new byte[destinationSize]);
        }

        public void reset() {
            buffer.clear();
            drained.clear();
            totalBytesWritten = 0;
            drainCount = 0;
        }

        @Override
        public java.nio.ByteBuffer getByteBuffer() {
            return buffer;
        }

        @Override
        public java.nio.ByteBuffer drain(java.nio.ByteBuffer buf) {
            buf.flip();
            totalBytesWritten += buf.remaining();
            drainCount++;
            drained.put(buf);
            buf.clear();
            return buf;
        }

        @Override
        public void writeBytes(java.nio.ByteBuffer data) {
            java.nio.ByteBuffer duplicate = data.duplicate();
            totalBytesWritten += duplicate.remaining();
            while (duplicate.hasRemaining()) {
                if (!buffer.hasRemaining()) {
                    drain(buffer);
                }
                int chunk = java.lang.Math.min(buffer.remaining(), duplicate.remaining());
                int oldLimit = duplicate.limit();
                duplicate.limit(duplicate.position() + chunk);
                buffer.put(duplicate);
                duplicate.limit(oldLimit);
            }
        }

        @Override
        public void writeBytes(byte[] data, int offset, int length) {
            totalBytesWritten += length;
            int position = offset;
            int remaining = length;
            while (remaining > 0) {
                if (!buffer.hasRemaining()) {
                    drain(buffer);
                }
                int chunk = java.lang.Math.min(buffer.remaining(), remaining);
                buffer.put(data, position, chunk);
                position += chunk;
                remaining -= chunk;
            }
        }
    }
}