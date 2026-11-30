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
public class PatternLayoutSerialize_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"64", "512"})
        public int messageSize;

        @Param({"%m%n", "%d [%t] %-5level %logger - %msg%n"})
        public String pattern;

        public org.apache.logging.log4j.core.layout.PatternLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder stringBuilder;
        public String messageText;
        public String loggerName;
        public String threadName;

        @Setup
        public void setup() {
            messageText = buildMessage(messageSize);
            loggerName = "benchmark.logger." + messageSize;
            threadName = java.lang.Thread.currentThread().getName();

            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withPattern(pattern)
                    .build();

            org.apache.logging.log4j.core.impl.MutableLogEvent mutableEvent =
                    new org.apache.logging.log4j.core.impl.MutableLogEvent();
            mutableEvent.setLoggerName(loggerName);
            mutableEvent.setLoggerFqcn(org.apache.logging.log4j.core.layout.PatternLayout.class.getName());
            mutableEvent.setLevel(org.apache.logging.log4j.Level.INFO);
            mutableEvent.setThreadName(threadName);
            mutableEvent.setThreadId(java.lang.Thread.currentThread().getId());
            mutableEvent.setThreadPriority(java.lang.Thread.currentThread().getPriority());
            mutableEvent.setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText));
            mutableEvent.setTimeMillis(java.lang.System.currentTimeMillis());
            event = mutableEvent;

            stringBuilder = new java.lang.StringBuilder(messageSize * 2);
        }

        private String buildMessage(int size) {
            java.lang.String seed = "pattern-layout-serialize-benchmark-message-";
            java.lang.StringBuilder builder = new java.lang.StringBuilder(size);
            while (builder.length() < size) {
                builder.append(seed);
            }
            builder.setLength(size);
            return builder.toString();
        }
    }

    @Benchmark
    public void serialize(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.StringBuilder localBuilder = state.stringBuilder;
        blackhole.consume(localBuilder);
        localBuilder.setLength(0);
        state.layout.serialize(state.event, localBuilder);
        blackhole.consume(localBuilder);
        blackhole.consume(localBuilder.toString());
    }
}