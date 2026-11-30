package org.apache.logging.log4j.core.filter;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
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
public class DynamicThresholdFilterFilter_WithLoggerLevelMarkerObjectThrowable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        @Param({"INFO", "ERROR"})
        public String levelName;

        @Param({"hit", "miss"})
        public String contextMode;

        public org.apache.logging.log4j.core.filter.DynamicThresholdFilter filter;
        public org.apache.logging.log4j.Level level;
        public java.lang.Object messageObject;
        public java.lang.Throwable throwable;
        public java.lang.String key;
        public java.lang.String contextValue;
        public org.apache.logging.log4j.Marker marker;

        @Setup
        public void setup() {
            this.key = new java.lang.String("benchmarkKey" + itemCount);

            org.apache.logging.log4j.core.util.KeyValuePair[] pairs =
                    new org.apache.logging.log4j.core.util.KeyValuePair[itemCount];
            org.apache.logging.log4j.Level[] levels = new org.apache.logging.log4j.Level[] {
                    org.apache.logging.log4j.Level.DEBUG,
                    org.apache.logging.log4j.Level.INFO,
                    org.apache.logging.log4j.Level.WARN,
                    org.apache.logging.log4j.Level.ERROR
            };
            for (int i = 0; i < itemCount; i++) {
                pairs[i] = new org.apache.logging.log4j.core.util.KeyValuePair(
                        new java.lang.String("user" + i),
                        levels[i % levels.length].name());
            }

            this.filter = org.apache.logging.log4j.core.filter.DynamicThresholdFilter.createFilter(
                    key,
                    pairs,
                    org.apache.logging.log4j.Level.ERROR,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            if ("hit".equals(contextMode)) {
                this.contextValue = new java.lang.String("user" + (itemCount / 2));
            } else {
                this.contextValue = new java.lang.String("missingUser" + itemCount);
            }

            org.apache.logging.log4j.ThreadContext.clearMap();
            org.apache.logging.log4j.ThreadContext.put(this.key, this.contextValue);

            this.level = org.apache.logging.log4j.Level.valueOf(this.levelName);
            this.messageObject = new java.lang.String("message-" + itemCount + '-' + contextMode + '-' + levelName);
            this.throwable = new java.lang.IllegalStateException("throwable-" + itemCount + '-' + contextMode + '-' + levelName);
            this.marker = org.apache.logging.log4j.MarkerManager.getMarker(new java.lang.String("MARKER" + itemCount));
        }
    }

    @Benchmark
    public void filter(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        org.apache.logging.log4j.core.Filter.Result result =
                state.filter.filter((org.apache.logging.log4j.core.Logger) null, state.level, state.marker, state.messageObject, state.throwable);
        blackhole.consume(result);
    }
}