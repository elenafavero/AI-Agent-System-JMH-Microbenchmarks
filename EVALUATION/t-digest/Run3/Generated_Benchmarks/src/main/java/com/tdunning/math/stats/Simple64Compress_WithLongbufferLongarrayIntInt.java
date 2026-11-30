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
import org.openjdk.jmh.infra.Blackhole;

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class Simple64Compress_WithLongbufferLongarrayIntInt {

    @Param({"256", "4096"})
    public int itemCount;

    public long[] uncompressedData;
    public java.nio.LongBuffer compressedBuffer;
    public int offset;
    public int size;

    @Setup(Level.Trial)
    public void setup() {
        uncompressedData = new long[itemCount];
        for (int i = 0; i < itemCount; i++) {
            uncompressedData[i] = i & 1L;
        }
        compressedBuffer = java.nio.LongBuffer.allocate(itemCount);
        offset = 0;
        size = itemCount;
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        compressedBuffer.clear();
    }

    @Benchmark
    public void compress(Blackhole blackhole) {
        Simple64.compress(compressedBuffer, uncompressedData, offset, size);
        blackhole.consume(compressedBuffer.position());
        blackhole.consume(compressedBuffer);
    }
}