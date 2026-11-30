package org.apache.logging.log4j.core.pattern;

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
public class HighlightConverterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"64", "256"})
        public int messageSize;

        @Param({
                "%-5level: %msg",
                "%d{ISO8601} [%t] %-5level %logger - %msg%n"
        })
        public String pattern;

        @Param({
                "STYLE=DEFAULT,disableAnsi=true",
                "STYLE=LOGBACK,disableAnsi=true"
        })
        public String styleOption;

        public org.apache.logging.log4j.core.pattern.HighlightConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public StringBuilder toAppendTo;
        public String messageText;
        public String loggerName;
        public String threadName;

        @Setup(Level.Trial)
        public void setup() {
            this.messageText = createMessage(messageSize);
            this.loggerName = "org.example.benchmark.HighlightLogger";
            this.threadName = "benchmark-thread";
            this.converter = org.apache.logging.log4j.core.pattern.HighlightConverter.newInstance(
                    null,
                    new String[] {pattern, styleOption});
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setLoggerName(loggerName)
                    .setThreadName(threadName)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .build();
            this.toAppendTo = new StringBuilder(messageSize * 2);
        }

        private String createMessage(int size) {
            StringBuilder builder = new StringBuilder(size);
            String seed = "log-event-message-";
            while (builder.length() < size) {
                builder.append(seed);
            }
            builder.setLength(size);
            return builder.toString();
        }
    }

    @Benchmark
    public void benchmarkFormat(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        StringBuilder localBuilder = state.toAppendTo;
        localBuilder.setLength(0);
        blackhole.consume(localBuilder);
        blackhole.consume(state.event);
        state.converter.format(state.event, localBuilder);
        blackhole.consume(localBuilder);
        blackhole.consume(localBuilder.length());
        blackhole.consume(localBuilder.toString());
    }
}