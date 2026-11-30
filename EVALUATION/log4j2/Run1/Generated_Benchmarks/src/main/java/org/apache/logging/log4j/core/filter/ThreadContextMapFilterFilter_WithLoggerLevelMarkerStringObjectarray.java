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
public class ThreadContextMapFilterFilter_WithLoggerLevelMarkerStringObjectarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"2", "8"})
        public int paramCount;

        @Param({"4", "16"})
        public int contextEntryCount;

        @Param({"true", "false"})
        public boolean matchingContext;

        public org.apache.logging.log4j.core.filter.ThreadContextMapFilter filter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public String message;
        public Object[] params;
        public java.util.Map<String, String> threadContextValues;

        @Setup
        public void setup() {
            java.util.Map<String, java.util.List<String>> pairs =
                    new java.util.HashMap<String, java.util.List<String>>();
            threadContextValues = new java.util.HashMap<String, String>();

            for (int i = 0; i < contextEntryCount - 1; i++) {
                String key = "unused-key-" + i;
                String value = "unused-value-" + i;
                java.util.List<String> values = new java.util.ArrayList<String>();
                values.add(value);
                pairs.put(key, values);
                threadContextValues.put(key, value);
            }

            java.util.List<String> matchingValues = new java.util.ArrayList<String>();
            matchingValues.add("match-value");
            pairs.put("bench-key", matchingValues);
            threadContextValues.put("bench-key", matchingContext ? "match-value" : "non-match-value");

            filter = new org.apache.logging.log4j.core.filter.ThreadContextMapFilter(
                    pairs,
                    true,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            logger = null;
            level = org.apache.logging.log4j.Level.INFO;
            marker = org.apache.logging.log4j.MarkerManager.getMarker("BENCHMARK_MARKER");
            message = "ThreadContextMapFilter benchmark message";

            params = new Object[paramCount];
            for (int i = 0; i < paramCount; i++) {
                params[i] = "value-" + i;
            }

            org.apache.logging.log4j.ThreadContext.clearMap();
            for (java.util.Map.Entry<String, String> entry : threadContextValues.entrySet()) {
                org.apache.logging.log4j.ThreadContext.put(entry.getKey(), entry.getValue());
            }
        }
    }

    @Benchmark
    public void benchmarkFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.filter);
        blackhole.consume(state.level);
        blackhole.consume(state.marker);
        blackhole.consume(state.message);
        blackhole.consume(state.params);
        blackhole.consume(state.threadContextValues);

        org.apache.logging.log4j.core.Filter.Result result =
                state.filter.filter(state.logger, state.level, state.marker, state.message, state.params);

        blackhole.consume(result);
    }
}