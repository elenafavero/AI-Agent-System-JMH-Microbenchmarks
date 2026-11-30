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
public class ThresholdFilterFilter_WithLoggerLevelMarkerStringObjectarray {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"INFO", "ERROR"})
        public String configuredLevelName;

        @Param({"DEBUG", "FATAL"})
        public String testLevelName;

        @Param({"4", "16"})
        public int paramCount;

        public org.apache.logging.log4j.core.filter.ThresholdFilter filter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level testLevel;
        public org.apache.logging.log4j.Marker marker;
        public String message;
        public Object[] params;

        @Setup(Level.Trial)
        public void setup() {
            org.apache.logging.log4j.Level configuredLevel = org.apache.logging.log4j.Level.valueOf(this.configuredLevelName);
            this.testLevel = org.apache.logging.log4j.Level.valueOf(this.testLevelName);
            this.filter = org.apache.logging.log4j.core.filter.ThresholdFilter.createFilter(
                    configuredLevel,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);
            this.logger = null;
            this.marker = org.apache.logging.log4j.MarkerManager.getMarker("BENCHMARK_MARKER");
            this.message = "Benchmark message for threshold filter evaluation";
            this.params = new Object[this.paramCount];
            for (int i = 0; i < this.paramCount; i++) {
                this.params[i] = "param-" + i;
            }
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.filter.ThresholdFilter localFilter = state.filter;
        org.apache.logging.log4j.core.Logger localLogger = state.logger;
        org.apache.logging.log4j.Level localTestLevel = state.testLevel;
        org.apache.logging.log4j.Marker localMarker = state.marker;
        String localMessage = state.message;
        Object[] localParams = state.params;

        blackhole.consume(localFilter);
        blackhole.consume(localLogger);
        blackhole.consume(localTestLevel);
        blackhole.consume(localMarker);
        blackhole.consume(localMessage);
        blackhole.consume(localParams);

        org.apache.logging.log4j.core.Filter.Result result =
                localFilter.filter(localLogger, localTestLevel, localMarker, localMessage, localParams);

        blackhole.consume(result);
    }
}