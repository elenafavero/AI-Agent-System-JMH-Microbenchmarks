package org.apache.logging.log4j.core.layout;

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
public class AbstractStringLayoutTobytearray_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"32", "256"})
        public int messageSize;

        @Param({"%d %p %c %m%n", "%d %p %c %X{userId} %X{requestId} %m%n"})
        public String pattern;

        public org.apache.logging.log4j.core.layout.PatternLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String loggerFqcn;
        public String threadName;
        public String messageText;
        public long timeMillis;
        public boolean endOfBatch;
        public boolean includeLocation;
        public java.util.Map<String, String> contextValues;

        @Setup
        public void setup() {
            loggerName = "benchmark.logger.AbstractStringLayout";
            loggerFqcn = AbstractStringLayoutTobytearray_WithLogevent.class.getName();
            threadName = java.lang.Thread.currentThread().getName();
            timeMillis = java.lang.System.currentTimeMillis();
            endOfBatch = false;
            includeLocation = true;
            messageText = buildMessage(messageSize);
            contextValues = new java.util.HashMap<>();
            contextValues.put("userId", "user-" + messageSize);
            contextValues.put("requestId", "request-" + (messageSize * 17));

            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withPattern(pattern)
                    .build();

            org.apache.logging.log4j.util.StringMap contextData =
                    org.apache.logging.log4j.core.impl.ContextDataFactory.createContextData(contextValues.size());
            for (java.util.Map.Entry<String, String> entry : contextValues.entrySet()) {
                contextData.putValue(entry.getKey(), entry.getValue());
            }

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(loggerFqcn)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(threadName)
                    .setTimeMillis(timeMillis)
                    .setContextData(contextData)
                    .setEndOfBatch(endOfBatch)
                    .setIncludeLocation(includeLocation)
                    .build();
        }

        private String buildMessage(int size) {
            StringBuilder builder = new StringBuilder(size);
            while (builder.length() < size) {
                builder.append("log4j-benchmark-message-");
            }
            return builder.substring(0, size);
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