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
public class AbstractStringLayoutSerializetostring_WithSerializer {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"32", "256", "1024"})
        public int messageLength;

        public TestStringLayout layout;
        public org.apache.logging.log4j.core.layout.AbstractStringLayout.Serializer serializer;
        public String loggerName;
        public String levelName;
        public String repeatedMessage;

        @Setup(Level.Trial)
        public void setup() {
            this.loggerName = "benchmark.logger";
            this.levelName = "INFO";
            this.repeatedMessage = createMessage(messageLength);
            this.layout = new TestStringLayout(java.nio.charset.StandardCharsets.UTF_8);
            this.serializer = new BenchmarkSerializer(repeatedMessage, loggerName, levelName);
        }

        private String createMessage(int size) {
            StringBuilder builder = new StringBuilder(size);
            while (builder.length() < size) {
                builder.append("abcdefghijklmnopqrstuvwxyz0123456789");
            }
            return builder.substring(0, size);
        }
    }

    @Benchmark
    public void serializeToString(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.layout);
        blackhole.consume(state.serializer);
        blackhole.consume(state.loggerName);
        blackhole.consume(state.levelName);
        blackhole.consume(state.repeatedMessage);
        String result = state.layout.serializeToString(state.serializer);
        blackhole.consume(result);
    }

    static final class TestStringLayout extends org.apache.logging.log4j.core.layout.AbstractStringLayout {
        TestStringLayout(java.nio.charset.Charset charset) {
            super(charset);
        }

        @Override
        public String toSerializable(org.apache.logging.log4j.core.LogEvent event) {
            return event.getMessage() == null ? "" : event.getMessage().getFormattedMessage();
        }
    }

    static final class BenchmarkSerializer implements org.apache.logging.log4j.core.layout.AbstractStringLayout.Serializer {
        private final String payload;
        private final String expectedLoggerName;
        private final String expectedLevelName;

        BenchmarkSerializer(String payload, String expectedLoggerName, String expectedLevelName) {
            this.payload = payload;
            this.expectedLoggerName = expectedLoggerName;
            this.expectedLevelName = expectedLevelName;
        }

        @Override
        public String toSerializable(org.apache.logging.log4j.core.LogEvent event) {
            String logger = event.getLoggerName();
            String level = event.getLevel() == null ? "" : event.getLevel().name();
            StringBuilder builder = new StringBuilder(payload.length() + logger.length() + level.length() + expectedLoggerName.length() + expectedLevelName.length() + 16);
            builder.append(payload);
            builder.append('|');
            builder.append(logger);
            builder.append('|');
            builder.append(level);
            builder.append('|');
            builder.append(expectedLoggerName);
            builder.append('|');
            builder.append(expectedLevelName);
            return builder.toString();
        }
    }
}