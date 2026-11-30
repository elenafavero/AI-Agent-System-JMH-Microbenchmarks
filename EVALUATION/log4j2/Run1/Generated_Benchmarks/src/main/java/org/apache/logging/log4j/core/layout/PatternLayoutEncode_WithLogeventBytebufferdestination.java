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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class PatternLayoutEncode_WithLogeventBytebufferdestination {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"128", "1024"})
        public int messageSize;

        @Param({"%m%n", "%d %p %c - %m%n"})
        public String pattern;

        public org.apache.logging.log4j.core.layout.PatternLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public ResizableByteBufferDestination destination;
        public String messageText;

        @Setup(Level.Trial)
        public void setup() {
            this.layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withPattern(this.pattern)
                    .build();

            char[] chars = new char[this.messageSize];
            java.util.Arrays.fill(chars, 'A');
            this.messageText = new String(chars);

            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("benchmark.logger")
                    .setLoggerFqcn("benchmark.Fqcn")
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(this.messageText))
                    .setThreadName(Thread.currentThread().getName())
                    .setTimeMillis(System.currentTimeMillis())
                    .build();

            this.destination = new ResizableByteBufferDestination();
            this.destination.reset();
        }
    }

    public static class ResizableByteBufferDestination implements org.apache.logging.log4j.core.layout.ByteBufferDestination {

        private java.nio.ByteBuffer byteBuffer = java.nio.ByteBuffer.allocate(256);
        private byte[] bytes = new byte[256];
        private int length;

        public void reset() {
            this.length = 0;
            this.byteBuffer.clear();
        }

        @Override
        public java.nio.ByteBuffer getByteBuffer() {
            return this.byteBuffer;
        }

        @Override
        public java.nio.ByteBuffer drain(java.nio.ByteBuffer buf) {
            buf.flip();
            int remaining = buf.remaining();
            ensureCapacity(this.length + remaining);
            buf.get(this.bytes, this.length, remaining);
            this.length += remaining;
            buf.clear();
            this.byteBuffer = buf;
            return this.byteBuffer;
        }

        @Override
        public void writeBytes(java.nio.ByteBuffer data) {
            int remaining = data.remaining();
            ensureCapacity(this.length + remaining);
            data.get(this.bytes, this.length, remaining);
            this.length += remaining;
        }

        @Override
        public void writeBytes(byte[] data, int offset, int length) {
            ensureCapacity(this.length + length);
            System.arraycopy(data, offset, this.bytes, this.length, length);
            this.length += length;
        }

        public int size() {
            return this.length + this.byteBuffer.position();
        }

        private void ensureCapacity(int required) {
            if (required <= this.bytes.length) {
                return;
            }
            int newCapacity = this.bytes.length;
            while (newCapacity < required) {
                newCapacity = newCapacity * 2;
            }
            this.bytes = java.util.Arrays.copyOf(this.bytes, newCapacity);
        }
    }

    @Benchmark
    public void encode(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.destination.reset();
        blackhole.consume(state.layout);
        blackhole.consume(state.event);
        blackhole.consume(state.messageText);
        blackhole.consume(state.destination);
        state.layout.encode(state.event, state.destination);
        blackhole.consume(state.destination.size());
        blackhole.consume(state.destination.getByteBuffer());
    }
}