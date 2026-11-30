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
        public int maxBurst;

        @Param({"16", "128"})
        public int rate;

        @Param({"64", "512"})
        public int eventCount;

        public org.apache.logging.log4j.core.filter.BurstFilter filter;
        public org.apache.logging.log4j.core.LogEvent[] events;
        public int index;
        public String loggerName;
        public String messagePrefix;

        @Setup(Level.Iteration)
        public void setup() {
            loggerName = "benchmarkLogger";
            messagePrefix = "benchmark-message-";
            filter = org.apache.logging.log4j.core.filter.BurstFilter.newBuilder()
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setRate(rate)
                    .setMaxBurst(maxBurst)
                    .setOnMatch(org.apache.logging.log4j.core.Filter.Result.NEUTRAL)
                    .setOnMismatch(org.apache.logging.log4j.core.Filter.Result.DENY)
                    .build();
            events = new org.apache.logging.log4j.core.LogEvent[eventCount];
            for (int i = 0; i < eventCount; i++) {
                org.apache.logging.log4j.message.Message message =
                        new org.apache.logging.log4j.message.SimpleMessage(messagePrefix + i);
                events[i] = new org.apache.logging.log4j.core.impl.MutableLogEvent();
                ((org.apache.logging.log4j.core.impl.MutableLogEvent) events[i]).setLoggerName(loggerName);
                ((org.apache.logging.log4j.core.impl.MutableLogEvent) events[i]).setLevel(org.apache.logging.log4j.Level.INFO);
                ((org.apache.logging.log4j.core.impl.MutableLogEvent) events[i]).setMessage(message);
            }
            index = 0;
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int currentIndex = state.index;
        org.apache.logging.log4j.core.LogEvent event = state.events[currentIndex];
        org.apache.logging.log4j.core.Filter.Result result = state.filter.filter(event);
        blackhole.consume(event);
        blackhole.consume(result);
        currentIndex++;
        if (currentIndex >= state.events.length) {
            currentIndex = 0;
        }
        state.index = currentIndex;
        blackhole.consume(currentIndex);
    }
}