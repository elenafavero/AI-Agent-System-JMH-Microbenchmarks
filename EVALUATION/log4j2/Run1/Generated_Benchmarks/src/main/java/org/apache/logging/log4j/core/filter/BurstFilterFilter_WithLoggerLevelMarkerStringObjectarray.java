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

        @Setup(Level.Iteration)
        public void setup() {
            filter = org.apache.logging.log4j.core.filter.BurstFilter.newBuilder()
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setRate(rate)
                    .setMaxBurst(maxBurst)
                    .setOnMatch(org.apache.logging.log4j.core.Filter.Result.NEUTRAL)
                    .setOnMismatch(org.apache.logging.log4j.core.Filter.Result.DENY)
                    .build();
            logger = null;
            level = org.apache.logging.log4j.Level.INFO;
            marker = org.apache.logging.log4j.MarkerManager.getMarker("BENCHMARK");
            messages = new java.lang.String[messageCount];
            paramsRing = new java.lang.Object[messageCount][];
            for (int i = 0; i < messageCount; i++) {
                messages[i] = "benchmark-message-" + i;
                java.lang.Object[] params = new java.lang.Object[paramCount];
                for (int j = 0; j < paramCount; j++) {
                    params[j] = java.lang.Integer.valueOf(i + j + 1);
                }
                paramsRing[i] = params;
            }
            index = 0;
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int currentIndex = state.index;
        state.index = currentIndex + 1;
        if (state.index == state.messages.length) {
            state.index = 0;
        }

        java.lang.String currentMessage = state.messages[currentIndex];
        java.lang.Object[] currentParams = state.paramsRing[currentIndex];

        blackhole.consume(currentIndex);
        blackhole.consume(currentMessage);
        blackhole.consume(currentParams);

        org.apache.logging.log4j.core.Filter.Result result =
                state.filter.filter(state.logger, state.level, state.marker, currentMessage, currentParams);
        blackhole.consume(result);
    }
}