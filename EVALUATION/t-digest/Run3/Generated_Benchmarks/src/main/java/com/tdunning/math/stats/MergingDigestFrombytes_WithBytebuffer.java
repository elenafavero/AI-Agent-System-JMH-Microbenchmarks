package com.tdunning.math.stats;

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
public class MergingDigestFrombytes_WithBytebuffer {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public double compression;
        public java.nio.ByteBuffer[] buffers;
        public int index;
        public double valueSeed;

        @Setup(Level.Trial)
        public void setup() {
            compression = 100.0d;
            valueSeed = 0.123d;
            buffers = new java.nio.ByteBuffer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                com.tdunning.math.stats.MergingDigest digest = new com.tdunning.math.stats.MergingDigest(compression);
                int valueCount = 256 + (i % 512);
                for (int j = 0; j < valueCount; j++) {
                    double value = ((j * 17) % 1000) + (i * valueSeed) + ((j % 7) * 0.25d);
                    digest.add(value);
                }
                java.nio.ByteBuffer buffer = java.nio.ByteBuffer.allocate(digest.smallByteSize());
                digest.asSmallBytes(buffer);
                buffer.flip();
                buffers[i] = buffer;
            }
            index = 0;
        }
    }

    @Benchmark
    public void fromBytes(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.nio.ByteBuffer source = state.buffers[state.index];
        state.index++;
        if (state.index >= state.itemCount) {
            state.index = 0;
        }
        java.nio.ByteBuffer input = source.duplicate();
        com.tdunning.math.stats.MergingDigest result = com.tdunning.math.stats.MergingDigest.fromBytes(input);
        blackhole.consume(result);
    }
}