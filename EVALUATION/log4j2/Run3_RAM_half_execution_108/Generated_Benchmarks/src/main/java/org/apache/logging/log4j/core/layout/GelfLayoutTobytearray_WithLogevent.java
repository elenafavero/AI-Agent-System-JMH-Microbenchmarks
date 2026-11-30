package org.apache.logging.log4j.core.layout;

import java.util.concurrent.TimeUnit;
import org.apache.logging.log4j.core.LoggerContext;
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
public class GelfLayoutTobytearray_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int messageRepeatCount;

        @Param({"2", "8"})
        public int additionalFieldCount;

        public org.apache.logging.log4j.core.layout.GelfLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public String messageText;
        public org.apache.logging.log4j.core.util.KeyValuePair[] additionalFields;

        @Setup(Level.Trial)
        public void setup() {
            java.lang.StringBuilder messageBuilder = new java.lang.StringBuilder();
            for (int i = 0; i < messageRepeatCount; i++) {
                messageBuilder.append("Structured GELF benchmark message segment ")
                        .append(i)
                        .append(" with payload value ")
                        .append(i * 31)
                        .append(' ');
            }
            messageText = messageBuilder.toString();

            additionalFields = new org.apache.logging.log4j.core.util.KeyValuePair[additionalFieldCount];
            for (int i = 0; i < additionalFieldCount; i++) {
                additionalFields[i] = new org.apache.logging.log4j.core.util.KeyValuePair(
                        "field" + i,
                        "value" + i + '_' + messageRepeatCount);
            }

            layout = org.apache.logging.log4j.core.layout.GelfLayout.newBuilder()
                    .setConfiguration(((LoggerContext) org.apache.logging.log4j.LogManager.getContext(false)).getConfiguration())
                    .setCompressionType(org.apache.logging.log4j.core.layout.GelfLayout.CompressionType.OFF)
                    .setIncludeThreadContext(true)
                    .setIncludeMapMessage(true)
                    .setIncludeNullDelimiter(false)
                    .setAdditionalFields(additionalFields)
                    .build();

            java.util.Map<String, String> contextMap = new java.util.HashMap<>();
            for (int i = 0; i < additionalFieldCount; i++) {
                contextMap.put("ctx" + i, "ctxValue" + i + '_' + messageRepeatCount);
            }

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("benchmark.logger")
                    .setLoggerFqcn("benchmark.logger.FQCN")
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(java.lang.Thread.currentThread().getName())
                    .setTimeMillis(java.lang.System.currentTimeMillis())
                    .setContextMap(contextMap)
                    .build();
        }
    }

    @Benchmark
    public void toByteArray(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.layout);
        blackhole.consume(state.event);
        blackhole.consume(state.messageText);
        blackhole.consume(state.additionalFields);
        byte[] result = state.layout.toByteArray(state.event);
        blackhole.consume(result);
    }
}