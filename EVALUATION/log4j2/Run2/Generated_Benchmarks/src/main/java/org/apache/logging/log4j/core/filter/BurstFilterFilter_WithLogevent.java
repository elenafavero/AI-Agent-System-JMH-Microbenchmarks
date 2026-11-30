package org.apache.logging.log4j.core.filter;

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
public class BurstFilterFilter_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"32", "256"})
        public int eventCount;

        @Param({"INFO", "DEBUG"})
        public String levelName;

        public org.apache.logging.log4j.core.filter.BurstFilter filter;
        public org.apache.logging.log4j.core.LogEvent[] events;
        public int index;
        public String loggerName;
        public String messagePrefix;

        @Setup(Level.Trial)
        public void setup() {
            loggerName = "benchmark.logger";
            messagePrefix = "benchmark-message-";
            filter = org.apache.logging.log4j.core.filter.BurstFilter.newBuilder()
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setRate(1000.0f)
                    .setMaxBurst(eventCount * 2L)
                    .setOnMatch(org.apache.logging.log4j.core.Filter.Result.ACCEPT)
                    .setOnMismatch(org.apache.logging.log4j.core.Filter.Result.DENY)
                    .build();
            events = new org.apache.logging.log4j.core.LogEvent[eventCount];
            org.apache.logging.log4j.Level eventLevel = org.apache.logging.log4j.Level.toLevel(levelName, org.apache.logging.log4j.Level.INFO);
            for (int i = 0; i < eventCount; i++) {
                org.apache.logging.log4j.message.Message message =
                        new org.apache.logging.log4j.message.SimpleMessage(messagePrefix + i);
                events[i] = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                        .setLoggerName(loggerName)
                        .setLevel(eventLevel)
                        .setMessage(message)
                        .build();
            }
            index = 0;
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.LogEvent event = state.events[state.index];
        blackhole.consume(event);
        org.apache.logging.log4j.core.Filter.Result result = state.filter.filter(event);
        blackhole.consume(result);
        state.index++;
        if (state.index >= state.events.length) {
            state.index = 0;
        }
    }
}