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
public class OutputStreamManagerDrain_WithBytebuffer {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "4096"})
        public int bufferSize;

        @Param({"64", "1024"})
        public int dataSize;

        public org.apache.logging.log4j.core.appender.OutputStreamManager manager;
        public java.nio.ByteBuffer byteBuffer;
        public byte[] data;
        public java.lang.String streamName;

        @Setup(Level.Trial)
        public void setupTrial() {
            streamName = new java.lang.String("benchmark-output-stream-manager");
            manager = new org.apache.logging.log4j.core.appender.OutputStreamManager(
                    new java.io.ByteArrayOutputStream(),
                    streamName,
                    null,
                    false,
                    bufferSize);
            data = new byte[dataSize];
            for (int i = 0; i < data.length; i++) {
                data[i] = (byte) (i + 1);
            }
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            byteBuffer = java.nio.ByteBuffer.wrap(new byte[bufferSize]);
            byteBuffer.put(data, 0, java.lang.Math.min(data.length, byteBuffer.remaining()));
            byteBuffer.flip();
        }
    }

    @Benchmark
    public void drain(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.manager);
        blackhole.consume(state.byteBuffer);
        java.nio.ByteBuffer result = state.manager.drain(state.byteBuffer);
        blackhole.consume(result);
    }
}