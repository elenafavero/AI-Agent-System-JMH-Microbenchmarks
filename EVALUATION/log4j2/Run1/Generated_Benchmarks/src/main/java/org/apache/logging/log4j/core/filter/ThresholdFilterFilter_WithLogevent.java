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
public class ThresholdFilterFilter_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"INFO", "ERROR"})
        public String thresholdName;

        @Param({"DEBUG", "FATAL"})
        public String eventLevelName;

        public org.apache.logging.log4j.core.filter.ThresholdFilter filter;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String messageText;
        public long timestamp;

        @Setup(Level.Trial)
        public void setup() {
            loggerName = "benchmarkLogger";
            messageText = "benchmark message payload";
            timestamp = java.lang.System.currentTimeMillis();

            org.apache.logging.log4j.Level thresholdLevel = org.apache.logging.log4j.Level.valueOf(thresholdName);
            org.apache.logging.log4j.Level eventLevel = org.apache.logging.log4j.Level.valueOf(eventLevelName);

            filter = org.apache.logging.log4j.core.filter.ThresholdFilter.createFilter(
                    thresholdLevel,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(ThresholdFilterFilter_WithLogevent.class.getName())
                    .setLevel(eventLevel)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setTimeMillis(timestamp)
                    .build();
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.filter.ThresholdFilter localFilter = state.filter;
        org.apache.logging.log4j.core.LogEvent localEvent = state.event;
        blackhole.consume(localFilter);
        blackhole.consume(localEvent);
        org.apache.logging.log4j.core.Filter.Result result = localFilter.filter(localEvent);
        blackhole.consume(result);
    }
}