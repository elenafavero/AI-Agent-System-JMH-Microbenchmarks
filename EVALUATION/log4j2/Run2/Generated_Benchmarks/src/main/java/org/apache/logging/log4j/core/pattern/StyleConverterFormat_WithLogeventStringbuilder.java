package org.apache.logging.log4j.core.pattern;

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
public class StyleConverterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"32", "256"})
        public int messageLength;

        @Param({"64", "512"})
        public int initialBufferSize;

        public org.apache.logging.log4j.core.pattern.StyleConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public StringBuilder stringBuilder;
        public String messageText;
        public String[] options;
        public org.apache.logging.log4j.core.config.Configuration configuration;

        @Setup
        public void setup() {
            configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
            messageText = createMessage(messageLength);
            options = new String[] {"%m %level %logger", "red,bold", "disableAnsi=false"};
            converter = org.apache.logging.log4j.core.pattern.StyleConverter.newInstance(configuration, options);
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("benchmark.logger")
                    .setLoggerFqcn(StyleConverterFormat_WithLogeventStringbuilder.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(Thread.currentThread().getName())
                    .setTimeMillis(System.currentTimeMillis())
                    .build();
            stringBuilder = new StringBuilder(initialBufferSize);
        }

        private String createMessage(int length) {
            StringBuilder builder = new StringBuilder(length);
            while (builder.length() < length) {
                builder.append("log-event-payload-");
            }
            return builder.substring(0, length);
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.pattern.StyleConverter currentConverter = state.converter;
        org.apache.logging.log4j.core.LogEvent currentEvent = state.event;
        StringBuilder currentBuilder = state.stringBuilder;
        currentBuilder.setLength(0);
        blackhole.consume(currentConverter);
        blackhole.consume(currentEvent);
        blackhole.consume(currentBuilder);
        currentConverter.format(currentEvent, currentBuilder);
        blackhole.consume(currentBuilder);
        blackhole.consume(currentBuilder.length());
        blackhole.consume(currentBuilder.toString());
    }
}