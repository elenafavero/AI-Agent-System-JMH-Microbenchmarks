package org.apache.logging.log4j.core.layout;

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
public class GelfLayoutCompress_WithBytearray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1024", "16384"})
        public int inputSize;

        @Param({"GZIP", "ZLIB"})
        public String compressionTypeName;

        public org.apache.logging.log4j.core.layout.GelfLayout layout;
        public org.apache.logging.log4j.core.LogEvent logEvent;
        public String messageText;

        @Setup(Level.Trial)
        public void setup() {
            this.layout = org.apache.logging.log4j.core.layout.GelfLayout.newBuilder()
                    .setHost("benchmark-host")
                    .setCompressionType(org.apache.logging.log4j.core.layout.GelfLayout.CompressionType.valueOf(this.compressionTypeName))
                    .setCompressionThreshold(1)
                    .build();

            char[] chars = new char[this.inputSize];
            for (int i = 0; i < chars.length; i++) {
                chars[i] = (char) ('A' + (i % 26));
            }
            this.messageText = new String(chars);

            this.logEvent = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("benchmark-logger")
                    .setLoggerFqcn(GelfLayoutCompress_WithBytearray.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(this.messageText))
                    .setTimeMillis(System.currentTimeMillis())
                    .build();
        }
    }

    @Benchmark
    public void compress(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.layout);
        blackhole.consume(state.messageText);
        blackhole.consume(state.logEvent);
        byte[] result = state.layout.toByteArray(state.logEvent);
        blackhole.consume(result);
    }
}