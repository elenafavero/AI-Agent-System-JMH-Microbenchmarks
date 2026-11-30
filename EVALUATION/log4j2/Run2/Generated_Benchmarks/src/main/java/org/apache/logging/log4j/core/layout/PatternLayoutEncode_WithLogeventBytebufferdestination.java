package org.apache.logging.log4j.core.layout;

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
public class PatternLayoutEncode_WithLogeventBytebufferdestination {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"32", "256"})
        public int messageSize;

        @Param({"%m%n", "%d %p %c - %m%n"})
        public String pattern;

        public org.apache.logging.log4j.core.layout.PatternLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public BlackholeByteBufferDestination destination;
        public String messageText;

        @Setup
        public void setUp() {
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withCharset(java.nio.charset.StandardCharsets.UTF_8)
                    .withPattern(pattern)
                    .build();
            messageText = buildMessage(messageSize);
            event = new org.apache.logging.log4j.core.impl.Log4jLogEvent.Builder()
                    .setLoggerName("benchmark.logger")
                    .setLoggerFqcn(PatternLayoutEncode_WithLogeventBytebufferdestination.class.getName())
                    .setThreadName(java.lang.Thread.currentThread().getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setTimeMillis(java.lang.System.currentTimeMillis())
                    .build();
            destination = new BlackholeByteBufferDestination(1024);
        }

        private String buildMessage(int size) {
            String alphabet = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
            StringBuilder builder = new StringBuilder(size);
            while (builder.length() < size) {
                builder.append(alphabet);
            }
            return builder.substring(0, size);
        }
    }

    @Benchmark
    public void encode(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.layout);
        blackhole.consume(state.event);
        blackhole.consume(state.destination);
        blackhole.consume(state.messageText);
        state.destination.reset(blackhole);
        state.layout.encode(state.event, state.destination);
        blackhole.consume(state.destination.getDrainedBytes());
        blackhole.consume(state.destination.getCurrentPosition());
    }

    public static class BlackholeByteBufferDestination implements org.apache.logging.log4j.core.layout.ByteBufferDestination {
        private java.nio.ByteBuffer byteBuffer;
        private org.openjdk.jmh.infra.Blackhole blackhole;
        private int drainedBytes;

        public BlackholeByteBufferDestination(int capacity) {
            this.byteBuffer = java.nio.ByteBuffer.allocate(capacity);
        }

        public void reset(org.openjdk.jmh.infra.Blackhole blackhole) {
            this.blackhole = blackhole;
            this.drainedBytes = 0;
            this.byteBuffer.clear();
        }

        public int getDrainedBytes() {
            return drainedBytes;
        }

        public int getCurrentPosition() {
            return byteBuffer.position();
        }

        @Override
        public java.nio.ByteBuffer getByteBuffer() {
            return byteBuffer;
        }

        @Override
        public java.nio.ByteBuffer drain(java.nio.ByteBuffer buf) {
            buf.flip();
            drainedBytes += buf.remaining();
            blackhole.consume(buf);
            blackhole.consume(drainedBytes);
            buf.clear();
            byteBuffer = buf;
            return byteBuffer;
        }

        @Override
        public void writeBytes(java.nio.ByteBuffer data) {
            java.nio.ByteBuffer duplicate = data.duplicate();
            drainedBytes += duplicate.remaining();
            blackhole.consume(duplicate);
            blackhole.consume(drainedBytes);
        }

        @Override
        public void writeBytes(byte[] data, int offset, int length) {
            drainedBytes += length;
            blackhole.consume(data);
            blackhole.consume(offset);
            blackhole.consume(length);
            blackhole.consume(drainedBytes);
        }
    }
}