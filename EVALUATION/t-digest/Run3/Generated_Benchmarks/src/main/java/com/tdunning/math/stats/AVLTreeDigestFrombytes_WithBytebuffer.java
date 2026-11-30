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
public class AVLTreeDigestFrombytes_WithBytebuffer {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        public double compression;
        public java.nio.ByteBuffer sourceBuffer;

        @Setup(Level.Trial)
        public void setup() {
            compression = 100.0;
            com.tdunning.math.stats.AVLTreeDigest digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
            java.util.Random random = new java.util.Random(itemCount);
            for (int i = 0; i < itemCount; i++) {
                digest.add(random.nextDouble() * 1000000.0, 1);
            }
            java.nio.ByteBuffer serialized = java.nio.ByteBuffer.allocate(digest.byteSize());
            digest.asBytes(serialized);
            serialized.flip();
            sourceBuffer = java.nio.ByteBuffer.allocate(serialized.remaining());
            sourceBuffer.put(serialized);
            sourceBuffer.flip();
        }
    }

    @Benchmark
    public void fromBytes(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.nio.ByteBuffer buffer = state.sourceBuffer.duplicate();
        com.tdunning.math.stats.AVLTreeDigest result = com.tdunning.math.stats.AVLTreeDigest.fromBytes(buffer);
        blackhole.consume(result);
    }
}