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
public class BurstFilterFilter_WithLoggerLevelMarkerStringObjectarray {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"16", "128"})
        public int rate;

        @Param({"32", "256"})
        public int maxBurst;

        @Param({"4", "16"})
        public int paramCount;

        @Param({"64", "256"})
        public int messageCount;

        public org.apache.logging.log4j.core.filter.BurstFilter filter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public java.lang.String[] messages;
        public java.lang.Object[][] paramsRing;
        public int index;

        @Setup
        public void setup() {
            this.filter = org.apache.logging.log4j.core.filter.BurstFilter.newBuilder()
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setRate(this.rate)
                    .setMaxBurst(this.maxBurst)
                    .setOnMatch(org.apache.logging.log4j.core.Filter.Result.NEUTRAL)
                    .setOnMismatch(org.apache.logging.log4j.core.Filter.Result.DENY)
                    .build();
            this.logger = null;
            this.level = org.apache.logging.log4j.Level.INFO;
            this.marker = org.apache.logging.log4j.MarkerManager.getMarker("BENCHMARK");
            this.messages = new java.lang.String[this.messageCount];
            this.paramsRing = new java.lang.Object[this.messageCount][];
            for (int i = 0; i < this.messageCount; i++) {
                this.messages[i] = "benchmark-message-" + i;
                final java.lang.Object[] params = new java.lang.Object[this.paramCount];
                for (int j = 0; j < this.paramCount; j++) {
                    params[j] = java.lang.Integer.valueOf(i + j + 1);
                }
                this.paramsRing[i] = params;
            }
            this.index = 0;
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        final int currentIndex = state.index;
        state.index = (currentIndex + 1) % state.messageCount;
        final java.lang.String msg = state.messages[currentIndex];
        final java.lang.Object[] params = state.paramsRing[currentIndex];
        blackhole.consume(msg);
        blackhole.consume(params);
        final org.apache.logging.log4j.core.Filter.Result result =
                state.filter.filter(state.logger, state.level, state.marker, msg, params);
        blackhole.consume(result);
    }
}