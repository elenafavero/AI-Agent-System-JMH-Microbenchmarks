package org.apache.logging.log4j.core.filter;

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

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MapFilterFilter_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int entryCount;

        public org.apache.logging.log4j.core.filter.MapFilter filter;
        public org.apache.logging.log4j.core.LogEvent event;
        public String keyPrefix;
        public String valuePrefix;
        public String eventLoggerName;
        public String eventMessageFormat;

        @Setup(Level.Trial)
        public void setup() {
            keyPrefix = new String("key");
            valuePrefix = new String("value");
            eventLoggerName = new String("benchmarkLogger");
            eventMessageFormat = new String("benchmarkMessage");

            java.util.Map<java.lang.String, java.util.List<java.lang.String>> filterMap =
                    new java.util.HashMap<java.lang.String, java.util.List<java.lang.String>>();
            java.util.Map<java.lang.String, java.lang.String> messageData =
                    new java.util.HashMap<java.lang.String, java.lang.String>();

            for (int i = 0; i < entryCount; i++) {
                java.lang.String key = keyPrefix + i;
                java.lang.String value = valuePrefix + i;

                java.util.List<java.lang.String> values = new java.util.ArrayList<java.lang.String>();
                values.add(value);
                filterMap.put(key, values);
                messageData.put(key, value);
            }

            filter = new org.apache.logging.log4j.core.filter.MapFilter(
                    filterMap,
                    false,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            org.apache.logging.log4j.message.StringMapMessage mapMessage =
                    new org.apache.logging.log4j.message.StringMapMessage();
            for (java.util.Map.Entry<java.lang.String, java.lang.String> entry : messageData.entrySet()) {
                mapMessage.with(entry.getKey(), entry.getValue());
            }

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(eventLoggerName)
                    .setLoggerFqcn(MapFilterFilter_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(mapMessage)
                    .setContextData(new org.apache.logging.log4j.util.SortedArrayStringMap())
                    .setContextStack(org.apache.logging.log4j.ThreadContext.EMPTY_STACK)
                    .setThreadName(java.lang.Thread.currentThread().getName())
                    .setThreadId(java.lang.Thread.currentThread().getId())
                    .setThreadPriority(java.lang.Thread.currentThread().getPriority())
                    .setTimeMillis(1L)
                    .build();
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.LogEvent localEvent = state.event;
        org.apache.logging.log4j.core.filter.MapFilter localFilter = state.filter;
        blackhole.consume(localEvent);
        blackhole.consume(localFilter);
        org.apache.logging.log4j.core.Filter.Result result = localFilter.filter(localEvent);
        blackhole.consume(result);
    }
}