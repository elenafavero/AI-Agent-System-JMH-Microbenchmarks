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
        @Param({"10", "100"})
        public int itemCount;

        public org.apache.logging.log4j.core.filter.MapFilter mapFilter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public org.apache.logging.log4j.message.MapMessage<?, ?> message;
        public java.lang.Throwable throwable;
        public java.util.Map<java.lang.String, java.util.List<java.lang.String>> filterData;
        public java.util.Map<java.lang.String, java.lang.String> messageData;
        public java.lang.String matchingKey;
        public java.lang.String matchingValue;

        @Setup(Level.Trial)
        public void setup() {
            this.filterData = new java.util.HashMap<>();
            this.messageData = new java.util.HashMap<>();

            for (int i = 0; i < this.itemCount; i++) {
                java.lang.String key = "key" + i;
                java.lang.String value = "value" + i;
                java.util.List<java.lang.String> values = new java.util.ArrayList<>(2);
                values.add(value);
                values.add(value + "_alt");
                this.filterData.put(key, values);
                this.messageData.put(key, value);
            }

            this.matchingKey = "key" + (this.itemCount / 2);
            this.matchingValue = "value" + (this.itemCount / 2);

            this.mapFilter = new org.apache.logging.log4j.core.filter.MapFilter(
                    this.filterData,
                    true,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            this.logger = null;
            this.level = org.apache.logging.log4j.Level.INFO;
            this.marker = org.apache.logging.log4j.MarkerManager.getMarker("BENCHMARK_MARKER");
            this.message = new org.apache.logging.log4j.message.StringMapMessage(this.messageData);
            this.throwable = new java.lang.IllegalStateException("benchmark-" + this.matchingKey + '-' + this.matchingValue);
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.logger);
        blackhole.consume(state.level);
        blackhole.consume(state.marker);
        blackhole.consume(state.message);
        blackhole.consume(state.throwable);
        blackhole.consume(state.filterData);
        blackhole.consume(state.messageData);
        blackhole.consume(state.matchingKey);
        blackhole.consume(state.matchingValue);
        blackhole.consume(state.mapFilter.filter(state.logger, state.level, state.marker, state.message, state.throwable));
    }
}