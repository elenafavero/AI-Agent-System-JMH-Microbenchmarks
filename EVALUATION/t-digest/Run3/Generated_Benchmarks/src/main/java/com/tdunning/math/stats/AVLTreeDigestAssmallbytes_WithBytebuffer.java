package com.tdunning.math.stats;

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
public class AVLTreeDigestAssmallbytes_WithBytebuffer {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"100", "1000"})
        public int itemCount;

        public double compression;
        public double[] values;
        public int weight;
        public com.tdunning.math.stats.AVLTreeDigest digest;
        public int bufferCapacity;

        @Setup
        public void setup() {
            compression = 100.0d;
            weight = 1;
            values = new double[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = ((i % 97) * 0.125d) + (i * 0.01d) + 1.0d;
            }
            digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
            for (int i = 0; i < itemCount; i++) {
                digest.add(values[i], weight);
            }
            bufferCapacity = digest.smallByteSize();
        }
    }

    @Benchmark
    public void asSmallBytes(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.nio.ByteBuffer buffer = java.nio.ByteBuffer.allocate(state.bufferCapacity);
        state.digest.asSmallBytes(buffer);
        blackhole.consume(buffer.position());
    }
}