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
public class Simple64Decompress_WithLongbufferLongarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"256", "4096"})
        public int itemCount;

        public long[] sourceData;
        public java.nio.LongBuffer compressedBuffer;
        public long[] uncompressedData;

        @Setup(Level.Trial)
        public void setup() {
            sourceData = new long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                sourceData[i] = i & 1L;
            }
            compressedBuffer = java.nio.LongBuffer.allocate(itemCount);
            Simple64.compress(compressedBuffer, sourceData, 0, itemCount);
            compressedBuffer.flip();
            uncompressedData = new long[itemCount];
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            java.util.Arrays.fill(uncompressedData, 0L);
            compressedBuffer.rewind();
        }
    }

    @Benchmark
    public void decompress(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int result = Simple64.decompress(state.compressedBuffer, state.uncompressedData);
        blackhole.consume(result);
        blackhole.consume(state.uncompressedData[0]);
        blackhole.consume(state.uncompressedData[result - 1]);
    }
}