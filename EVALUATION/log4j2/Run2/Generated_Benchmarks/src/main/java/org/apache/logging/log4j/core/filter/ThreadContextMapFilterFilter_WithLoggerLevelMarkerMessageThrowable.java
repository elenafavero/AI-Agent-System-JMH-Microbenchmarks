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
public class ThreadContextMapFilterFilter_WithLoggerLevelMarkerMessageThrowable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"4", "16"})
        public int itemCount;

        public org.apache.logging.log4j.core.filter.ThreadContextMapFilter filter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public org.apache.logging.log4j.message.Message message;
        public java.lang.Throwable throwable;
        public java.util.Map<java.lang.String, java.util.List<java.lang.String>> pairs;
        public java.lang.String[] keys;
        public java.lang.String[] values;

        @Setup(Level.Trial)
        public void setup() {
            pairs = new java.util.HashMap<java.lang.String, java.util.List<java.lang.String>>();
            keys = new java.lang.String[itemCount];
            values = new java.lang.String[itemCount];
            for (int i = 0; i < itemCount; i++) {
                java.lang.String key = "key" + i;
                java.lang.String value = "value" + i;
                keys[i] = key;
                values[i] = value;
                java.util.List<java.lang.String> list = new java.util.ArrayList<java.lang.String>();
                list.add(value);
                pairs.put(key, list);
            }

            filter = new org.apache.logging.log4j.core.filter.ThreadContextMapFilter(
                    pairs,
                    true,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            logger = null;
            level = org.apache.logging.log4j.Level.INFO;
            marker = org.apache.logging.log4j.MarkerManager.getMarker("MARKER_" + itemCount);
            message = new org.apache.logging.log4j.message.SimpleMessage("message-" + itemCount);
            throwable = new java.lang.IllegalStateException("throwable-" + itemCount);

            org.apache.logging.log4j.ThreadContext.clearMap();
            for (int i = 0; i < itemCount; i++) {
                org.apache.logging.log4j.ThreadContext.put(keys[i], values[i]);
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
        blackhole.consume(state.pairs);
        blackhole.consume(state.keys);
        blackhole.consume(state.values);
        blackhole.consume(state.filter.filter(state.logger, state.level, state.marker, state.message, state.throwable));
    }
}