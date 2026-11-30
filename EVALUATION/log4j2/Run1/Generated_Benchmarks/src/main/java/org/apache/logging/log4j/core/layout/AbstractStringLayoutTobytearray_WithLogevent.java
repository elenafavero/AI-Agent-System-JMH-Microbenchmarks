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
public class AbstractStringLayoutTobytearray_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"64", "1024"})
        public int messageSize;

        @Param({"%m%n", "%d %p %c - %m%n"})
        public String pattern;

        public org.apache.logging.log4j.core.layout.PatternLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String threadName;
        public String messageText;
        public String fqcn;

        @Setup(Level.Trial)
        public void setup() {
            this.loggerName = "benchmark.logger";
            this.threadName = "benchmark-thread";
            this.fqcn = AbstractStringLayoutTobytearray_WithLogevent.class.getName();
            this.messageText = createMessage(messageSize);
            this.layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withPattern(pattern)
                    .withCharset(java.nio.charset.StandardCharsets.UTF_8)
                    .build();
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(fqcn)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(threadName)
                    .setTimeMillis(System.currentTimeMillis())
                    .build();
        }

        private String createMessage(int size) {
            StringBuilder builder = new StringBuilder(size);
            String seed = "BenchmarkMessage";
            while (builder.length() < size) {
                builder.append(seed);
                builder.append('-');
                builder.append(size);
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