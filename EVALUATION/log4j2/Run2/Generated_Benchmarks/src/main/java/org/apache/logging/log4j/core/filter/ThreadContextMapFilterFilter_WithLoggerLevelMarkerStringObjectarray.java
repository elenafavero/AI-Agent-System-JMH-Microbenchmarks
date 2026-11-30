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
public class ThreadContextMapFilterFilter_WithLoggerLevelMarkerStringObjectarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"2", "8"})
        public int pairCount;

        @Param({"2", "6"})
        public int argumentCount;

        public org.apache.logging.log4j.core.filter.ThreadContextMapFilter filter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public String message;
        public Object[] arguments;

        @Setup(Level.Trial)
        public void setup() {
            java.util.Map<String, java.util.List<String>> pairs =
                    new java.util.HashMap<String, java.util.List<String>>();
            for (int i = 0; i < pairCount; i++) {
                java.util.List<String> values = new java.util.ArrayList<String>();
                values.add("value" + i);
                values.add("alt" + i);
                pairs.put("key" + i, values);
                org.apache.logging.log4j.ThreadContext.put("key" + i, "value" + i);
            }
            filter = new org.apache.logging.log4j.core.filter.ThreadContextMapFilter(
                    pairs,
                    true,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);
            logger = null;
            level = org.apache.logging.log4j.Level.INFO;
            marker = null;
            message = "benchmark-message";
            arguments = new Object[argumentCount];
            for (int i = 0; i < argumentCount; i++) {
                arguments[i] = "arg" + i;
            }
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.logger);
        blackhole.consume(state.level);
        blackhole.consume(state.marker);
        blackhole.consume(state.message);
        blackhole.consume(state.arguments);
        org.apache.logging.log4j.core.Filter.Result result =
                state.filter.filter(state.logger, state.level, state.marker, state.message, state.arguments);
        blackhole.consume(result);
    }
}