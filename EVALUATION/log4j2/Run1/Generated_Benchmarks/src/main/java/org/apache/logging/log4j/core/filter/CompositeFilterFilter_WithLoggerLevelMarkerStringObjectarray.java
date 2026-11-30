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
public class CompositeFilterFilter_WithLoggerLevelMarkerStringObjectarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"4", "16"})
        public int filterCount;

        @Param({"2", "8"})
        public int paramCount;

        public org.apache.logging.log4j.core.filter.CompositeFilter compositeFilter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public String message;
        public Object[] params;

        @Setup
        public void setup() {
            org.apache.logging.log4j.core.Filter[] filters = new org.apache.logging.log4j.core.Filter[filterCount];
            for (int i = 0; i < filterCount; i++) {
                filters[i] = new CyclingNeutralFilter();
            }
            compositeFilter = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(filters);
            logger = null;
            level = org.apache.logging.log4j.Level.INFO;
            marker = org.apache.logging.log4j.MarkerManager.getMarker("BENCHMARK_MARKER");
            message = "Benchmark message for CompositeFilter.filter invocation";
            params = new Object[paramCount];
            for (int i = 0; i < paramCount; i++) {
                params[i] = "param-" + i;
            }
        }
    }

    public static class CyclingNeutralFilter extends org.apache.logging.log4j.core.filter.AbstractFilter {
        @Override
        public org.apache.logging.log4j.core.Filter.Result filter(
                final org.apache.logging.log4j.core.Logger logger,
                final org.apache.logging.log4j.Level level,
                final org.apache.logging.log4j.Marker marker,
                final String msg,
                final Object... params) {
            return org.apache.logging.log4j.core.Filter.Result.NEUTRAL;
        }
    }

    @Benchmark
    public void benchmarkFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.compositeFilter);
        blackhole.consume(state.logger);
        blackhole.consume(state.level);
        blackhole.consume(state.marker);
        blackhole.consume(state.message);
        blackhole.consume(state.params);
        for (Object param : state.params) {
            blackhole.consume(param);
        }
        org.apache.logging.log4j.core.Filter.Result result =
                state.compositeFilter.filter(state.logger, state.level, state.marker, state.message, state.params);
        blackhole.consume(result);
    }
}