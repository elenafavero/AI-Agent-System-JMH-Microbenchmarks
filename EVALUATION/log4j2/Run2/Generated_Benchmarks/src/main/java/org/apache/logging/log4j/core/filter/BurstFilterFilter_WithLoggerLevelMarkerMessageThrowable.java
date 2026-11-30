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
public class BurstFilterFilter_WithLoggerLevelMarkerMessageThrowable {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"16", "128"})
        public int rate;

        @Param({"32", "256"})
        public int maxBurst;

        @Param({"64", "256"})
        public int messageCount;

        public org.apache.logging.log4j.core.filter.BurstFilter filter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public org.apache.logging.log4j.message.Message[] messages;
        public java.lang.Throwable[] throwables;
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
            this.messages = new org.apache.logging.log4j.message.Message[this.messageCount];
            this.throwables = new java.lang.Throwable[this.messageCount];
            for (int i = 0; i < this.messageCount; i++) {
                this.messages[i] = new org.apache.logging.log4j.message.SimpleMessage("benchmark-message-" + i);
                this.throwables[i] = new java.lang.IllegalStateException("benchmark-throwable-" + i);
            }
            this.index = 0;
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int currentIndex = state.index;
        org.apache.logging.log4j.message.Message message = state.messages[currentIndex];
        java.lang.Throwable throwable = state.throwables[currentIndex];
        blackhole.consume(message);
        blackhole.consume(throwable);
        org.apache.logging.log4j.core.Filter.Result result =
                state.filter.filter(state.logger, state.level, state.marker, message, throwable);
        blackhole.consume(result);
        currentIndex++;
        if (currentIndex >= state.messageCount) {
            currentIndex = 0;
        }
        state.index = currentIndex;
        blackhole.consume(state.index);
    }
}