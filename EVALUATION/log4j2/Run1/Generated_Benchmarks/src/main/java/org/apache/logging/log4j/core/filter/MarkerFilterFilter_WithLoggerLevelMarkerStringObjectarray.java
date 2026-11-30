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
@State(Scope.Benchmark)
public class MarkerFilterFilter_WithLoggerLevelMarkerStringObjectarray {

    @Param({"2", "8"})
    public int paramCount;

    public org.apache.logging.log4j.core.filter.MarkerFilter filter;
    public org.apache.logging.log4j.Level level;
    public org.apache.logging.log4j.Marker marker;
    public java.lang.String message;
    public java.lang.Object[] params;

    @Setup(Level.Trial)
    public void setup() {
        filter = org.apache.logging.log4j.core.filter.MarkerFilter.createFilter(
                "BENCHMARK_MARKER",
                org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                org.apache.logging.log4j.core.Filter.Result.DENY);
        level = org.apache.logging.log4j.Level.INFO;
        marker = org.apache.logging.log4j.MarkerManager.getMarker("BENCHMARK_MARKER");
        message = "benchmark-message";
        params = new java.lang.Object[paramCount];
        for (int i = 0; i < paramCount; i++) {
            params[i] = "value-" + i;
        }
    }

    @Benchmark
    public void filter(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(level);
        blackhole.consume(marker);
        blackhole.consume(message);
        blackhole.consume(params);
        for (java.lang.Object param : params) {
            blackhole.consume(param);
        }
        org.apache.logging.log4j.core.Filter.Result result =
                filter.filter((org.apache.logging.log4j.core.Logger) null, level, marker, message, params);
        blackhole.consume(result);
    }
}