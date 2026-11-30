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
public class StructuredDataFilterFilter_WithLoggerLevelMarkerMessageThrowable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public org.apache.logging.log4j.core.filter.StructuredDataFilter filter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public org.apache.logging.log4j.message.Message message;
        public java.lang.Throwable throwable;
        public java.lang.String loggerName;
        public java.lang.String markerName;
        public java.lang.String messageFormat;
        public java.lang.String type;
        public java.lang.String id;
        public java.lang.String throwableMessage;

        @Setup(Level.Trial)
        public void setup() {
            this.loggerName = new java.lang.String("benchmarkLogger");
            this.markerName = new java.lang.String("BENCHMARK");
            this.messageFormat = new java.lang.String("Benchmark message");
            this.type = new java.lang.String("benchmarkType");
            this.id = new java.lang.String("benchmarkId");
            this.throwableMessage = new java.lang.String("benchmarkThrowable");
            this.level = org.apache.logging.log4j.Level.INFO;
            this.marker = org.apache.logging.log4j.MarkerManager.getMarker(this.markerName);
            this.throwable = new java.lang.IllegalStateException(this.throwableMessage);

            org.apache.logging.log4j.core.util.KeyValuePair[] pairs =
                    new org.apache.logging.log4j.core.util.KeyValuePair[this.itemCount];
            for (int i = 0; i < this.itemCount; i++) {
                pairs[i] = new org.apache.logging.log4j.core.util.KeyValuePair(
                        "key" + i,
                        "value" + i);
            }
            this.filter = org.apache.logging.log4j.core.filter.StructuredDataFilter.createFilter(
                    pairs,
                    "and",
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            this.logger = null;

            org.apache.logging.log4j.message.StructuredDataMessage structuredDataMessage =
                    new org.apache.logging.log4j.message.StructuredDataMessage(this.id, this.messageFormat, this.type);
            for (int i = 0; i < this.itemCount; i++) {
                structuredDataMessage.put("key" + i, "value" + i);
            }
            this.message = structuredDataMessage;
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.filter);
        blackhole.consume(state.logger);
        blackhole.consume(state.level);
        blackhole.consume(state.marker);
        blackhole.consume(state.message);
        blackhole.consume(state.throwable);
        org.apache.logging.log4j.core.Filter.Result result =
                state.filter.filter(state.logger, state.level, state.marker, state.message, state.throwable);
        blackhole.consume(result);
    }
}