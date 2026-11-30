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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class DynamicThresholdFilterFilter_WithLoggerLevelMarkerMessageThrowable {

    @Param({"10", "100"})
    public int pairCount;

    public java.lang.String key;
    public java.lang.String selectedValue;
    public org.apache.logging.log4j.Level loggerLevel;
    public org.apache.logging.log4j.Marker marker;
    public org.apache.logging.log4j.message.Message message;
    public java.lang.Throwable throwable;
    public DynamicThresholdFilter filter;

    @Setup(Level.Trial)
    public void setup() {
        key = new java.lang.String("userRole");
        selectedValue = new java.lang.String("role-match");
        loggerLevel = org.apache.logging.log4j.Level.INFO;
        marker = null;
        message = new org.apache.logging.log4j.message.SimpleMessage(new java.lang.String("benchmark-message"));
        throwable = new java.lang.IllegalStateException(new java.lang.String("benchmark-throwable"));

        org.apache.logging.log4j.core.util.KeyValuePair[] pairs = new org.apache.logging.log4j.core.util.KeyValuePair[pairCount];
        for (int i = 0; i < pairCount - 1; i++) {
            pairs[i] = new org.apache.logging.log4j.core.util.KeyValuePair(
                    new java.lang.String("role-" + i),
                    org.apache.logging.log4j.Level.ERROR.name());
        }
        pairs[pairCount - 1] = new org.apache.logging.log4j.core.util.KeyValuePair(selectedValue, org.apache.logging.log4j.Level.DEBUG.name());

        filter = DynamicThresholdFilter.createFilter(
                key,
                pairs,
                org.apache.logging.log4j.Level.WARN,
                org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                org.apache.logging.log4j.core.Filter.Result.DENY);

        org.apache.logging.log4j.ThreadContext.put(key, selectedValue);
    }

    @Benchmark
    public void filter(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(filter);
        blackhole.consume(key);
        blackhole.consume(selectedValue);
        blackhole.consume(loggerLevel);
        blackhole.consume(marker);
        blackhole.consume(message);
        blackhole.consume(throwable);
        org.apache.logging.log4j.core.Filter.Result result =
                filter.filter((org.apache.logging.log4j.core.Logger) null, loggerLevel, marker, message, throwable);
        blackhole.consume(result);
    }
}