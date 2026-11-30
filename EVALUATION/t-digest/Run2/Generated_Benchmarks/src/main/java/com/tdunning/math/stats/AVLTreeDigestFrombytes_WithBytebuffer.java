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
            compression = 100.0d;
            com.tdunning.math.stats.AVLTreeDigest digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
            for (int i = 0; i < itemCount; i++) {
                double value = ((i * 17) % (itemCount + 31)) + (i % 7) * 0.125d + 0.5d;
                int weight = (i % 5) + 1;
                digest.add(value, weight);
            }
            sourceBuffer = java.nio.ByteBuffer.allocate(digest.byteSize());
            digest.asBytes(sourceBuffer);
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