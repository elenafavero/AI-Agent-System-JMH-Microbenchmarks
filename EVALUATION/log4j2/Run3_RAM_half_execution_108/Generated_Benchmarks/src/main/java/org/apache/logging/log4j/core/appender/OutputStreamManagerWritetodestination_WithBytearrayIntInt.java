package org.apache.logging.log4j.core.appender;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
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
public class OutputStreamManagerWritetodestination_WithBytearrayIntInt {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "4096"})
        public int inputSize;

        public byte[] bytes;
        public int offset;
        public int length;
        public java.io.ByteArrayOutputStream outputStream;
        public org.apache.logging.log4j.core.appender.OutputStreamManager manager;
        public int expectedSize;
        public byte firstByte;
        public byte lastByte;

        @Setup(Level.Trial)
        public void setup() {
            bytes = new byte[inputSize + 16];
            for (int i = 0; i < bytes.length; i++) {
                bytes[i] = (byte) (i * 31 + 7);
            }
            offset = 3;
            length = inputSize;
            outputStream = new java.io.ByteArrayOutputStream(inputSize);
            manager = new org.apache.logging.log4j.core.appender.OutputStreamManager(
                    outputStream,
                    "benchmarkStream",
                    null,
                    false);
            expectedSize = length;
            firstByte = bytes[offset];
            lastByte = bytes[offset + length - 1];
        }

        @Setup(Level.Invocation)
        public void resetOutput() {
            outputStream.reset();
        }
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public void writeToDestination(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.manager.writeToDestination(state.bytes, state.offset, state.length);
        blackhole.consume(state.outputStream.size());
        blackhole.consume(state.outputStream.toString().length());
        blackhole.consume(state.expectedSize);
        blackhole.consume(state.firstByte);
        blackhole.consume(state.lastByte);
    }
}