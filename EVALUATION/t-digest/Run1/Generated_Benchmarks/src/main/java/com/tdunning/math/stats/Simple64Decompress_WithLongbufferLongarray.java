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
        @Param({"128", "1024"})
        public int itemCount;

        @Param({"binary", "small", "mixed"})
        public String distribution;

        public long[] sourceData;
        public long[] compressedData;
        public int compressedLength;
        public long[] uncompressedData;

        @Setup(Level.Trial)
        public void setup() {
            sourceData = new long[itemCount];
            fillSourceData();

            compressedData = new long[itemCount];
            java.nio.LongBuffer compressionBuffer = java.nio.LongBuffer.wrap(compressedData);
            Simple64.compress(compressionBuffer, sourceData, 0, sourceData.length);
            compressedLength = compressionBuffer.position();

            uncompressedData = new long[itemCount];

            java.nio.LongBuffer verificationBuffer = java.nio.LongBuffer.wrap(compressedData, 0, compressedLength);
            int decoded = Simple64.decompress(verificationBuffer, uncompressedData);
            if (decoded != itemCount) {
                throw new IllegalStateException("Decoded item count mismatch: " + decoded + " != " + itemCount);
            }
            for (int i = 0; i < itemCount; i++) {
                if (uncompressedData[i] != sourceData[i]) {
                    throw new IllegalStateException("Decoded value mismatch at index " + i);
                }
            }
        }

        private void fillSourceData() {
            if ("binary".equals(distribution)) {
                for (int i = 0; i < itemCount; i++) {
                    sourceData[i] = ((i * 31L) + itemCount) & 1L;
                }
            } else if ("small".equals(distribution)) {
                for (int i = 0; i < itemCount; i++) {
                    sourceData[i] = ((i * 17L) + itemCount) & 1023L;
                }
            } else {
                for (int i = 0; i < itemCount; i++) {
                    int selector = i % 4;
                    if (selector == 0) {
                        sourceData[i] = ((i * 13L) + itemCount) & 3L;
                    } else if (selector == 1) {
                        sourceData[i] = ((i * 29L) + itemCount) & 255L;
                    } else if (selector == 2) {
                        sourceData[i] = ((i * 43L) + itemCount) & 65535L;
                    } else {
                        sourceData[i] = ((i * 67L) + itemCount) & ((1L << 20) - 1L);
                    }
                }
            }
        }
    }

    @Benchmark
    public void decompress(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.nio.LongBuffer compressedBuffer = java.nio.LongBuffer.wrap(state.compressedData, 0, state.compressedLength);
        int decoded = Simple64.decompress(compressedBuffer, state.uncompressedData);

        long checksum = 0L;
        for (int i = 0; i < decoded; i++) {
            checksum = (checksum * 31L) + state.uncompressedData[i];
        }

        blackhole.consume(compressedBuffer);
        blackhole.consume(decoded);
        blackhole.consume(checksum);
        blackhole.consume(state.uncompressedData);
    }
}