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

        @Param({"2", "4"})
        public int pairCount;

        @Param({"DEBUG", "INFO"})
        public String loggerLevelName;

        @Param({"user1", "user3"})
        public String contextValue;

        public org.apache.logging.log4j.core.filter.DynamicThresholdFilter filter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public String message;
        public Object[] params;
        public String key;

        @Setup
        public void setup() {
            key = new String("user");
            org.apache.logging.log4j.core.util.KeyValuePair[] pairs = new org.apache.logging.log4j.core.util.KeyValuePair[pairCount];
            for (int i = 0; i < pairCount; i++) {
                String value = "user" + i;
                String threshold;
                switch (i % 4) {
                    case 0:
                        threshold = "DEBUG";
                        break;
                    case 1:
                        threshold = "INFO";
                        break;
                    case 2:
                        threshold = "WARN";
                        break;
                    default:
                        threshold = "ERROR";
                        break;
                }
                pairs[i] = new org.apache.logging.log4j.core.util.KeyValuePair(value, threshold);
            }
            filter = org.apache.logging.log4j.core.filter.DynamicThresholdFilter.createFilter(
                    key,
                    pairs,
                    org.apache.logging.log4j.Level.ERROR,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);
            logger = org.apache.logging.log4j.core.LoggerContext.getContext(false).getRootLogger();
            level = org.apache.logging.log4j.Level.valueOf(loggerLevelName);
            marker = org.apache.logging.log4j.MarkerManager.getMarker("BENCHMARK");
            message = new String("benchmark-message");
            params = new Object[] {contextValue, Integer.valueOf(pairCount), loggerLevelName};
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.ThreadContext.put(state.key, state.contextValue);
        blackhole.consume(state.filter);
        blackhole.consume(state.logger);
        blackhole.consume(state.level);
        blackhole.consume(state.marker);
        blackhole.consume(state.message);
        blackhole.consume(state.params);
        org.apache.logging.log4j.core.Filter.Result result =
                state.filter.filter(state.logger, state.level, state.marker, state.message, state.params);
        blackhole.consume(result);
        org.apache.logging.log4j.ThreadContext.remove(state.key);
    }
}