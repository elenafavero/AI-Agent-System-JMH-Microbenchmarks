package org.apache.logging.log4j.core.appender;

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
public class AbstractOutputStreamAppenderAppend_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100"})
        public int messageSize;

        public org.apache.logging.log4j.core.appender.OutputStreamAppender appender;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.io.ByteArrayOutputStream outputStream;
        public String loggerName;
        public String threadName;
        public String pattern;
        public String appenderName;
        public String messageText;

        @Setup(Level.Trial)
        public void setup() {
            loggerName = "benchmark.logger";
            threadName = "benchmark-thread";
            pattern = "%d{UNIX_MILLIS} [%t] %-5level %logger - %msg%n";
            appenderName = "benchmarkAppender";
            messageText = buildMessage(messageSize);

            outputStream = new java.io.ByteArrayOutputStream(messageSize * 4);
            appender = org.apache.logging.log4j.core.appender.OutputStreamAppender.newBuilder()
                    .setName(appenderName)
                    .setTarget(outputStream)
                    .setFollow(false)
                    .setLayout(
                            org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                                    .withConfiguration(new org.apache.logging.log4j.core.config.NullConfiguration())
                                    .withPattern(pattern)
                                    .build())
                    .build();
            appender.start();

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(AbstractOutputStreamAppenderAppend_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setThreadName(threadName)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .build();
        }

        @Setup(Level.Invocation)
        public void resetStream() {
            outputStream.reset();
        }

        private String buildMessage(int size) {
            String seed = "The quick brown fox jumps over the lazy dog 1234567890 ";
            StringBuilder builder = new StringBuilder(size);
            while (builder.length() < size) {
                builder.append(seed);
            }
            return builder.substring(0, size);
        }
    }

    @Benchmark
    public void append(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.appender);
        blackhole.consume(state.event);
        state.appender.append(state.event);
        blackhole.consume(state.outputStream.size());
        blackhole.consume(state.outputStream.toByteArray());
    }
}