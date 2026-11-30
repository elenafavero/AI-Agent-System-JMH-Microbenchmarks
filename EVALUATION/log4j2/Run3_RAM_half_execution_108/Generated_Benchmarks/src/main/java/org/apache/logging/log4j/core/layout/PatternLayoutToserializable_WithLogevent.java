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
public class PatternLayoutToserializable_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int messageSize;

        @Param({"%d %p %c %m%n", "%d %p %c %X{userId} %X{requestId} %m%n"})
        public String pattern;

        public org.apache.logging.log4j.core.layout.PatternLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String threadName;
        public String messageText;
        public java.util.Map<String, String> contextValues;
        public long timeMillis;
        public boolean includeLocation;

        @Setup(Level.Trial)
        public void setup() {
            loggerName = "benchmark.logger.PatternLayout";
            threadName = java.lang.Thread.currentThread().getName();
            includeLocation = true;
            timeMillis = java.lang.System.currentTimeMillis();
            messageText = buildMessage(messageSize);
            contextValues = new java.util.HashMap<>();
            contextValues.put("userId", "user-" + messageSize);
            contextValues.put("requestId", "request-" + (messageSize * 31));
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withPattern(pattern)
                    .build();
            org.apache.logging.log4j.core.impl.ContextDataFactory.createContextData();
            org.apache.logging.log4j.util.StringMap contextData =
                    org.apache.logging.log4j.core.impl.ContextDataFactory.createContextData(contextValues.size());
            for (java.util.Map.Entry<String, String> entry : contextValues.entrySet()) {
                contextData.putValue(entry.getKey(), entry.getValue());
            }
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(PatternLayoutToserializable_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(threadName)
                    .setTimeMillis(timeMillis)
                    .setIncludeLocation(includeLocation)
                    .setSource(new java.lang.StackTraceElement(
                            "org.apache.logging.log4j.core.layout.PatternLayoutToserializable_WithLogevent",
                            "benchmarkToSerializable",
                            "PatternLayoutToserializable_WithLogevent.java",
                            messageSize))
                    .setContextData(contextData)
                    .build();
        }

        private String buildMessage(int size) {
            String seed = "PatternLayout benchmark message payload ";
            StringBuilder builder = new StringBuilder(size * seed.length());
            for (int i = 0; i < size; i++) {
                builder.append(seed).append(i).append(' ');
            }
            return builder.toString();
        }
    }

    @Benchmark
    public void benchmarkToSerializable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.layout);
        blackhole.consume(state.event);
        blackhole.consume(state.loggerName);
        blackhole.consume(state.threadName);
        blackhole.consume(state.messageText);
        blackhole.consume(state.contextValues);
        String result = state.layout.toSerializable(state.event);
        blackhole.consume(result);
    }
}