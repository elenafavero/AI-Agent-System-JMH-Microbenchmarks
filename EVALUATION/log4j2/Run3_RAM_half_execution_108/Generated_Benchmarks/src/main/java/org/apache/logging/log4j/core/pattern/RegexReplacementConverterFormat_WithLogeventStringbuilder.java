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
public class RegexReplacementConverterFormat_WithLogeventStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"8", "64"})
        public int repeatCount;

        public org.apache.logging.log4j.core.pattern.RegexReplacementConverter converter;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.StringBuilder target;
        public java.lang.String messageText;
        public java.lang.String loggerName;
        public java.lang.String[] options;

        @Setup(Level.Trial)
        public void setup() {
            java.lang.StringBuilder messageBuilder = new java.lang.StringBuilder();
            for (int i = 0; i < repeatCount; i++) {
                messageBuilder.append("segment.");
                messageBuilder.append(i);
                messageBuilder.append("-value.");
            }
            messageText = messageBuilder.toString();

            java.lang.StringBuilder loggerBuilder = new java.lang.StringBuilder("org.apache.logging.log4j.benchmark.logger");
            for (int i = 0; i < repeatCount; i++) {
                loggerBuilder.append('.');
                loggerBuilder.append("component");
                loggerBuilder.append(i);
            }
            loggerName = loggerBuilder.toString();

            options = new java.lang.String[] {"%logger %msg%n", "\\.", "/"};

            org.apache.logging.log4j.core.LoggerContext context = org.apache.logging.log4j.core.LoggerContext.getContext();
            converter = org.apache.logging.log4j.core.pattern.RegexReplacementConverter.newInstance(context.getConfiguration(), options);

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLevel(org.apache.logging.log4j.Level.DEBUG)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .build();

            target = new java.lang.StringBuilder(messageText.length() + loggerName.length() + 32);
        }

        @Setup(Level.Invocation)
        public void reset() {
            target.setLength(0);
        }
    }

    @Benchmark
    public void format(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.event);
        blackhole.consume(state.target);
        blackhole.consume(state.converter);
        state.converter.format(state.event, state.target);
        blackhole.consume(state.target);
        blackhole.consume(state.target.toString());
    }
}