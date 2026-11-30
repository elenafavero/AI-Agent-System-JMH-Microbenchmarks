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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class GelfLayoutTobytearray_WithLogevent {

    @Param({"10", "100"})
    public int messageRepeatCount;

    @Param({"0", "1024"})
    public int compressionThresholdValue;

    private org.apache.logging.log4j.core.layout.GelfLayout layout;
    private org.apache.logging.log4j.core.LogEvent event;
    private String messageText;
    private java.util.Map<String, String> contextMapData;

    @Setup(Level.Trial)
    public void setup() {
        this.messageText = buildMessage(messageRepeatCount);
        this.contextMapData = new java.util.HashMap<>();
        this.contextMapData.put("requestId", "req-" + messageRepeatCount);
        this.contextMapData.put("userId", "user-" + (messageRepeatCount * 17));
        this.contextMapData.put("operation", "benchmark-toByteArray");
        this.contextMapData.put("component", "gelf-layout");

        this.layout = org.apache.logging.log4j.core.layout.GelfLayout.newBuilder()
                .setConfiguration(new org.apache.logging.log4j.core.config.DefaultConfiguration())
                .setHost("benchmark-host-" + messageRepeatCount)
                .setCompressionType(org.apache.logging.log4j.core.layout.GelfLayout.CompressionType.GZIP)
                .setCompressionThreshold(compressionThresholdValue)
                .build();

        this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                .setLoggerName("benchmark.logger." + messageRepeatCount)
                .setLoggerFqcn("benchmark.Fqcn" + messageRepeatCount)
                .setLevel(org.apache.logging.log4j.Level.INFO)
                .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                .setContextData(createContextData(contextMapData))
                .setThreadName(java.lang.Thread.currentThread().getName())
                .setTimeMillis(System.currentTimeMillis())
                .build();
    }

    @Benchmark
    public void toByteArray(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(layout);
        blackhole.consume(event);
        byte[] result = layout.toByteArray(event);
        blackhole.consume(result);
    }

    private static String buildMessage(int repeatCount) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < repeatCount; i++) {
            builder.append("Structured GELF benchmark message segment ")
                    .append(i)
                    .append(" with payload value ")
                    .append(repeatCount + i)
                    .append(' ');
        }
        return builder.toString();
    }

    private static org.apache.logging.log4j.util.StringMap createContextData(java.util.Map<String, String> values) {
        org.apache.logging.log4j.util.SortedArrayStringMap stringMap = new org.apache.logging.log4j.util.SortedArrayStringMap();
        for (java.util.Map.Entry<String, String> entry : values.entrySet()) {
            stringMap.putValue(entry.getKey(), entry.getValue());
        }
        return stringMap;
    }
}