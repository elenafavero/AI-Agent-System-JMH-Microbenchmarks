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
public class CompositeFilterFilter_WithLoggerLevelMarkerObjectThrowable {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100"})
        public int filterCount;

        public org.apache.logging.log4j.core.filter.CompositeFilter compositeFilter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public java.lang.Object message;
        public java.lang.Throwable throwable;

        @Setup(Level.Trial)
        public void setup() {
            org.apache.logging.log4j.core.Filter[] filters = new org.apache.logging.log4j.core.Filter[filterCount];
            for (int i = 0; i < filterCount; i++) {
                filters[i] = new NeutralFilter();
            }
            compositeFilter = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(filters);
            logger = org.apache.logging.log4j.core.LoggerContext.getContext().getLogger("benchmark-" + filterCount);
            level = org.apache.logging.log4j.Level.INFO;
            marker = org.apache.logging.log4j.MarkerManager.getMarker("BENCHMARK_MARKER_" + filterCount);
            message = "benchmark-message-" + filterCount;
            throwable = new java.lang.IllegalStateException("benchmark-throwable-" + filterCount);
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.logger);
        blackhole.consume(state.level);
        blackhole.consume(state.marker);
        blackhole.consume(state.message);
        blackhole.consume(state.throwable);
        org.apache.logging.log4j.core.Filter.Result result =
                state.compositeFilter.filter(state.logger, state.level, state.marker, state.message, state.throwable);
        blackhole.consume(result);
    }

    public static class NeutralFilter extends org.apache.logging.log4j.core.filter.AbstractFilter {
        @Override
        public org.apache.logging.log4j.core.Filter.Result filter(
                org.apache.logging.log4j.core.Logger logger,
                org.apache.logging.log4j.Level level,
                org.apache.logging.log4j.Marker marker,
                java.lang.Object msg,
                java.lang.Throwable t) {
            return org.apache.logging.log4j.core.Filter.Result.NEUTRAL;
        }
    }
}