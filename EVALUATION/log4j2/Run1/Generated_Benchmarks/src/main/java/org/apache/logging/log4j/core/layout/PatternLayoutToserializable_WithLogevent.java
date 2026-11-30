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

        @Param({"%m%n", "%d %p %c - %m%n"})
        public String pattern;

        public org.apache.logging.log4j.core.layout.PatternLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public String messageText;

        @Setup(Level.Trial)
        public void setup() {
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withPattern(pattern)
                    .build();

            char[] chars = new char[messageSize];
            java.util.Arrays.fill(chars, 'A');
            messageText = new String(chars);

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("benchmark.logger")
                    .setLoggerFqcn("benchmark.Fqcn")
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setTimeMillis(System.currentTimeMillis())
                    .build();
        }
    }

    @Benchmark
    public void toSerializable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.layout);
        blackhole.consume(state.event);
        blackhole.consume(state.messageText);
        String result = state.layout.toSerializable(state.event);
        blackhole.consume(result);
    }
}