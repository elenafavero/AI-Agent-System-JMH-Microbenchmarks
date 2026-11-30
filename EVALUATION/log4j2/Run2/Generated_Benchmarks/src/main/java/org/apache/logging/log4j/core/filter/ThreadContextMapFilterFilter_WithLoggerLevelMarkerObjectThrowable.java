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
public class ThreadContextMapFilterFilter_WithLoggerLevelMarkerObjectThrowable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public org.apache.logging.log4j.core.filter.ThreadContextMapFilter filter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public java.lang.Object message;
        public java.lang.Throwable throwable;
        public java.util.List<java.lang.String> insertedKeys;
        public java.util.List<java.lang.String> insertedValues;
        public java.util.Map<java.lang.String, java.util.List<java.lang.String>> pairs;

        @Setup(Level.Trial)
        public void setup() {
            pairs = new java.util.HashMap<java.lang.String, java.util.List<java.lang.String>>();
            insertedKeys = new java.util.ArrayList<java.lang.String>(itemCount);
            insertedValues = new java.util.ArrayList<java.lang.String>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                java.lang.String key = "benchKey" + i;
                java.lang.String value = "benchValue" + i;
                java.util.List<java.lang.String> values = new java.util.ArrayList<java.lang.String>(1);
                values.add(value);
                pairs.put(key, values);
                insertedKeys.add(key);
                insertedValues.add(value);
            }
            filter = new org.apache.logging.log4j.core.filter.ThreadContextMapFilter(
                    pairs,
                    true,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);
            logger = null;
            level = org.apache.logging.log4j.Level.INFO;
            marker = org.apache.logging.log4j.MarkerManager.getMarker("BENCHMARK_MARKER_" + itemCount);
            message = "benchmark-message-" + itemCount;
            throwable = new java.lang.IllegalStateException("benchmark-throwable-" + itemCount);
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            org.apache.logging.log4j.ThreadContext.clearMap();
            for (int i = 0; i < insertedKeys.size(); i++) {
                org.apache.logging.log4j.ThreadContext.put(insertedKeys.get(i), insertedValues.get(i));
            }
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.filter);
        blackhole.consume(state.logger);
        blackhole.consume(state.level);
        blackhole.consume(state.marker);
        blackhole.consume(state.message);
        blackhole.consume(state.throwable);
        blackhole.consume(state.insertedKeys);
        blackhole.consume(state.insertedValues);
        blackhole.consume(state.pairs);
        org.apache.logging.log4j.core.Filter.Result result =
                state.filter.filter(state.logger, state.level, state.marker, state.message, state.throwable);
        blackhole.consume(result);
    }
}