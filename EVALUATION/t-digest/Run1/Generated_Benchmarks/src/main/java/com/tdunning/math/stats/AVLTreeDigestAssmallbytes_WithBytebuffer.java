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
public class AVLTreeDigestAssmallbytes_WithBytebuffer {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        @Param({"50.0", "100.0"})
        public double compression;

        public com.tdunning.math.stats.AVLTreeDigest digest;
        public java.nio.ByteBuffer buffer;
        public double valueSeed;
        public int weightSeed;
        public int bufferCapacity;

        @Setup(Level.Trial)
        public void setup() {
            digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
            valueSeed = compression * 0.01d + itemCount * 0.0001d;
            weightSeed = (int) compression + 1;
            for (int i = 0; i < itemCount; i++) {
                double value = java.lang.Math.sin(valueSeed + i * 0.13d) * 1000.0d + i * 0.5d;
                int weight = (i % weightSeed) + 1;
                digest.add(value, weight);
            }
            bufferCapacity = digest.smallByteSize() + 64;
            buffer = java.nio.ByteBuffer.allocate(bufferCapacity);
        }

        @Setup(Level.Invocation)
        public void resetBuffer() {
            buffer.clear();
        }
    }

    @Benchmark
    public void asSmallBytes(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.nio.ByteBuffer localBuffer = state.buffer;
        com.tdunning.math.stats.AVLTreeDigest localDigest = state.digest;
        blackhole.consume(localBuffer);
        blackhole.consume(localDigest);
        localDigest.asSmallBytes(localBuffer);
        blackhole.consume(localBuffer.position());
        blackhole.consume(localBuffer);
    }
}