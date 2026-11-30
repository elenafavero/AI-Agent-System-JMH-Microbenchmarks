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

        @Param({"32", "256"})
        public int messageSize;

        @Param({"%m%n", "%d [%t] %-5level %logger - %msg%n"})
        public String pattern;

        public org.apache.logging.log4j.core.layout.PatternLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String threadName;
        public String messageText;
        public org.apache.logging.log4j.message.Message message;

        @Setup(Level.Trial)
        public void setup() {
            loggerName = "benchmark.logger." + messageSize;
            threadName = java.lang.Thread.currentThread().getName();
            messageText = buildMessage(messageSize);
            message = new org.apache.logging.log4j.message.SimpleMessage(messageText);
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
            mutableEvent.setMessage(message);
            mutableEvent.setTimeMillis(java.lang.System.currentTimeMillis());
            event = mutableEvent;
        }

        private String buildMessage(int size) {
            String seed = "pattern-layout-benchmark-message-";
            StringBuilder builder = new StringBuilder(size);
            while (builder.length() < size) {
                builder.append(seed);
            }
            return builder.substring(0, size);
        }
    }

    @Benchmark
    public void toSerializable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.layout);
        blackhole.consume(state.event);
        blackhole.consume(state.message);
        blackhole.consume(state.messageText);
        blackhole.consume(state.loggerName);
        blackhole.consume(state.threadName);
        String result = state.layout.toSerializable(state.event);
        blackhole.consume(result);
    }
}