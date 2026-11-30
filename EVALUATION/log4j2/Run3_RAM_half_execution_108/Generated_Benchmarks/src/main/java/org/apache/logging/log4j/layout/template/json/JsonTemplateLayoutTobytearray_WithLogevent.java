package org.apache.logging.log4j.layout.template.json;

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
public class JsonTemplateLayoutTobytearray_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100"})
        public int messageRepeatCount;

        @Param({"2", "8"})
        public int contextEntryCount;

        public org.apache.logging.log4j.core.StringLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.String loggerName;
        public java.lang.String threadName;
        public java.lang.String messageText;
        public java.util.Map<java.lang.String, java.lang.String> contextMap;

        @Setup(Level.Trial)
        public void setup() {
            loggerName = "benchmark.logger." + messageRepeatCount;
            threadName = "benchmark-thread-" + contextEntryCount;

            java.lang.StringBuilder messageBuilder = new java.lang.StringBuilder();
            for (int i = 0; i < messageRepeatCount; i++) {
                messageBuilder.append("json-template-layout-benchmark-segment-")
                        .append(i)
                        .append("-payload-")
                        .append(i * 17)
                        .append(' ');
            }
            messageText = messageBuilder.toString();

            contextMap = new java.util.HashMap<>();
            for (int i = 0; i < contextEntryCount; i++) {
                contextMap.put("key" + i, "value" + i + "-" + messageRepeatCount);
            }

            layout = org.apache.logging.log4j.core.layout.JsonLayout.newBuilder()
                    .setConfiguration(new org.apache.logging.log4j.core.config.DefaultConfiguration())
                    .setCharset(java.nio.charset.StandardCharsets.UTF_8)
                    .build();

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(JsonTemplateLayoutTobytearray_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setContextMap(contextMap)
                    .setThreadName(threadName)
                    .setTimeMillis(System.currentTimeMillis())
                    .build();
        }
    }

    @Benchmark
    public void toByteArray(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.layout);
        blackhole.consume(state.event);
        byte[] result = state.layout.toByteArray(state.event);
        blackhole.consume(result);
    }
}