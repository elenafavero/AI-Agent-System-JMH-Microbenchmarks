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

        public org.apache.logging.log4j.core.layout.PatternLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public String messageText;
        public org.apache.logging.log4j.message.Message message;
        public String loggerName;
        public String threadName;

        @Setup
        public void setup() {
            loggerName = "benchmark.logger." + messageSize;
            threadName = java.lang.Thread.currentThread().getName();
            messageText = buildMessage(messageSize);
            message = new org.apache.logging.log4j.message.SimpleMessage(messageText);
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withPattern("%d{ISO8601} [%t] %-5level %logger - %msg%n")
                    .withCharset(java.nio.charset.StandardCharsets.UTF_8)
                    .build();
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(AbstractStringLayoutTobytearray_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setThreadName(threadName)
                    .setMessage(message)
                    .setTimeMillis(System.currentTimeMillis())
                    .build();
        }

        private String buildMessage(int size) {
            StringBuilder builder = new StringBuilder(size);
            while (builder.length() < size) {
                builder.append("log4j-layout-benchmark-");
            }
            return builder.substring(0, size);
        }
    }

    @Benchmark
    public void toByteArray(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.layout);
        blackhole.consume(state.event);
        blackhole.consume(state.messageText);
        blackhole.consume(state.message);
        byte[] result = state.layout.toByteArray(state.event);
        blackhole.consume(result);
    }
}