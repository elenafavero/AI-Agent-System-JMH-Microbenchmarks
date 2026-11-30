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
public class MapFilterFilter_WithLoggerLevelMarkerMessageThrowable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"8", "64"})
        public int entryCount;

        public org.apache.logging.log4j.core.filter.MapFilter filter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public org.apache.logging.log4j.message.Message message;
        public java.lang.Throwable throwable;
        public java.util.Map<java.lang.String, java.lang.String> messageData;

        @Setup
        public void setup() {
            this.messageData = new java.util.HashMap<java.lang.String, java.lang.String>();
            org.apache.logging.log4j.core.util.KeyValuePair[] pairs =
                    new org.apache.logging.log4j.core.util.KeyValuePair[this.entryCount];

            for (int i = 0; i < this.entryCount; i++) {
                java.lang.String key = "key" + i;
                java.lang.String value = "value" + i;
                this.messageData.put(key, value);
                pairs[i] = new org.apache.logging.log4j.core.util.KeyValuePair(key, value);
            }

            this.filter = org.apache.logging.log4j.core.filter.MapFilter.createFilter(
                    pairs,
                    "and",
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);
            this.logger = null;
            this.level = org.apache.logging.log4j.Level.INFO;
            this.marker = null;
            this.message = new org.apache.logging.log4j.message.StringMapMessage(this.messageData);
            this.throwable = new java.lang.IllegalStateException("benchmark-" + this.entryCount);
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.Filter.Result result =
                state.filter.filter(state.logger, state.level, state.marker, state.message, state.throwable);
        blackhole.consume(state.filter);
        blackhole.consume(state.logger);
        blackhole.consume(state.level);
        blackhole.consume(state.marker);
        blackhole.consume(state.message);
        blackhole.consume(state.throwable);
        blackhole.consume(state.messageData);
        blackhole.consume(result);
    }
}