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
public class ThreadContextMapFilterFilter_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"4", "16"})
        public int entryCount;

        public org.apache.logging.log4j.core.filter.ThreadContextMapFilter filter;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String loggerFqcn;
        public String messageText;
        public long timestamp;

        @Setup(Level.Trial)
        public void setup() {
            loggerName = "benchmarkLogger";
            loggerFqcn = ThreadContextMapFilterFilter_WithLogevent.class.getName();
            messageText = "thread-context-map-filter benchmark message";
            timestamp = System.currentTimeMillis();

            java.util.Map<String, java.util.List<String>> pairs = new java.util.HashMap<>();
            for (int i = 0; i < entryCount; i++) {
                java.util.List<String> values = new java.util.ArrayList<>(2);
                values.add("value-" + i);
                values.add("alt-" + i);
                pairs.put("key-" + i, values);
            }

            filter = new org.apache.logging.log4j.core.filter.ThreadContextMapFilter(
                    pairs,
                    true,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            org.apache.logging.log4j.ThreadContext.clearMap();
            for (int i = 0; i < entryCount; i++) {
                org.apache.logging.log4j.ThreadContext.put("key-" + i, "value-" + i);
            }

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(loggerFqcn)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setTimeMillis(timestamp)
                    .build();
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.filter.ThreadContextMapFilter filter = state.filter;
        org.apache.logging.log4j.core.LogEvent event = state.event;
        blackhole.consume(filter);
        blackhole.consume(event);
        org.apache.logging.log4j.core.Filter.Result result = filter.filter(event);
        blackhole.consume(result);
    }
}