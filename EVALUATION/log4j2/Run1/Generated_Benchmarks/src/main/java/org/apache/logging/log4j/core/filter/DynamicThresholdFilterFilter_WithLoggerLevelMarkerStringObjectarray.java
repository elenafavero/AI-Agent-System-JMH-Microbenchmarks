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
public class DynamicThresholdFilterFilter_WithLoggerLevelMarkerStringObjectarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"4", "16"})
        public int paramCount;

        public DynamicThresholdFilter filter;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public String message;
        public Object[] params;

        @Setup(Level.Trial)
        public void setup() {
            String key = new String("userRole");
            org.apache.logging.log4j.core.util.KeyValuePair[] pairs = new org.apache.logging.log4j.core.util.KeyValuePair[] {
                    new org.apache.logging.log4j.core.util.KeyValuePair("admin", "DEBUG"),
                    new org.apache.logging.log4j.core.util.KeyValuePair("service", "INFO"),
                    new org.apache.logging.log4j.core.util.KeyValuePair("guest", "WARN")
            };
            filter = DynamicThresholdFilter.createFilter(
                    key,
                    pairs,
                    org.apache.logging.log4j.Level.ERROR,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);
            level = org.apache.logging.log4j.Level.INFO;
            marker = org.apache.logging.log4j.MarkerManager.getMarker(new String("BENCHMARK_MARKER"));
            message = new String("Dynamic threshold filter message payload");
            params = new Object[paramCount];
            for (int i = 0; i < paramCount; i++) {
                params[i] = Integer.valueOf(i + 1);
            }
            org.apache.logging.log4j.ThreadContext.put(key, new String("service"));
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.filter);
        blackhole.consume(state.level);
        blackhole.consume(state.marker);
        blackhole.consume(state.message);
        blackhole.consume(state.params);
        for (Object param : state.params) {
            blackhole.consume(param);
        }
        org.apache.logging.log4j.core.Filter.Result result =
                state.filter.filter((org.apache.logging.log4j.core.Logger) null, state.level, state.marker, state.message, state.params);
        blackhole.consume(result);
    }
}