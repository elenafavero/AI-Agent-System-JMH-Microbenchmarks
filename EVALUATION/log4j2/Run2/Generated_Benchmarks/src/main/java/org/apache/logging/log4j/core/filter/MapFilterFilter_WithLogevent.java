package org.apache.logging.log4j.core.filter;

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
public class MapFilterFilter_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100"})
        public int entryCount;

        public org.apache.logging.log4j.core.filter.MapFilter mapFilter;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String loggerFqcn;
        public org.apache.logging.log4j.Level level;
        public String matchingValue;
        public org.apache.logging.log4j.message.StringMapMessage message;
        public org.apache.logging.log4j.core.util.KeyValuePair[] pairs;

        @Setup
        public void setup() {
            loggerName = "benchmark.logger";
            loggerFqcn = MapFilterFilter_WithLogevent.class.getName();
            level = org.apache.logging.log4j.Level.INFO;
            matchingValue = "value-1";

            pairs = new org.apache.logging.log4j.core.util.KeyValuePair[entryCount];
            message = new org.apache.logging.log4j.message.StringMapMessage();

            for (int i = 0; i < entryCount; i++) {
                String key = "key-" + i;
                String value = "value-" + i;
                pairs[i] = new org.apache.logging.log4j.core.util.KeyValuePair(key, value);
                message.put(key, value);
            }

            mapFilter = org.apache.logging.log4j.core.filter.MapFilter.createFilter(
                    pairs,
                    "and",
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(loggerFqcn)
                    .setLevel(level)
                    .setMessage(message)
                    .build();
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.pairs);
        blackhole.consume(state.message);
        blackhole.consume(state.mapFilter);
        blackhole.consume(state.event);
        org.apache.logging.log4j.core.Filter.Result result = state.mapFilter.filter(state.event);
        blackhole.consume(result);
    }
}