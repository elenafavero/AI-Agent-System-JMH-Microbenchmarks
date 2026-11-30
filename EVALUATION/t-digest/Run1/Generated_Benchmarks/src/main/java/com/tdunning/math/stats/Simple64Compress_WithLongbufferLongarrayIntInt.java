package com.tdunning.math.stats;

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

import java.util.concurrent.TimeUnit;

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

    public long[] unCompressedData;
    public java.nio.LongBuffer compressedBuffer;
    public int offset;
    public int size;

    @Setup
    public void setup() {
        unCompressedData = new long[itemCount];
        for (int i = 0; i < itemCount; i++) {
            unCompressedData[i] = i % 2 == 0 ? (i & 1L) : (i & 3L);
        }
        compressedBuffer = java.nio.LongBuffer.allocate(itemCount);
        offset = 0;
        size = itemCount;
    }

    @Benchmark
    public void benchmark(org.openjdk.jmh.infra.Blackhole blackhole) {
        compressedBuffer.clear();
        Simple64.compress(compressedBuffer, unCompressedData, offset, size);
        blackhole.consume(compressedBuffer);
        blackhole.consume(compressedBuffer.position());
        blackhole.consume(unCompressedData);
        blackhole.consume(offset);
        blackhole.consume(size);
    }
}