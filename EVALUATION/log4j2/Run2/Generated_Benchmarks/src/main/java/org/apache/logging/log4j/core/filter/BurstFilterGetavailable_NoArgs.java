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
public class BurstFilterGetavailable_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"16", "256", "1024"})
        public int maxBurst;

        @Param({"8", "64"})
        public int preConsumed;

        public int rate;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.core.Filter.Result onMatch;
        public org.apache.logging.log4j.core.Filter.Result onMismatch;
        public java.lang.String messagePrefix;
        public org.apache.logging.log4j.core.filter.BurstFilter filter;

        @Setup
        public void setup() {
            rate = 100;
            level = org.apache.logging.log4j.Level.INFO;
            onMatch = org.apache.logging.log4j.core.Filter.Result.NEUTRAL;
            onMismatch = org.apache.logging.log4j.core.Filter.Result.DENY;
            messagePrefix = "message-";
            filter = org.apache.logging.log4j.core.filter.BurstFilter.newBuilder()
                    .setLevel(level)
                    .setRate(rate)
                    .setMaxBurst(maxBurst)
                    .setOnMatch(onMatch)
                    .setOnMismatch(onMismatch)
                    .build();

            int consumed = java.lang.Math.min(preConsumed, maxBurst - 1);
            for (int i = 0; i < consumed; i++) {
                org.apache.logging.log4j.core.Filter.Result result = filter.filter(
                        (org.apache.logging.log4j.core.Logger) null,
                        level,
                        (org.apache.logging.log4j.Marker) null,
                        messagePrefix + i,
                        (java.lang.Object) null);
                org.openjdk.jmh.infra.Blackhole.consumeCPU(1);
                if (result == null) {
                    throw new java.lang.IllegalStateException("Unexpected null filter result");
                }
            }
        }
    }

    @Benchmark
    public void benchmarkGetAvailable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.filter);
        int available = state.filter.getAvailable();
        blackhole.consume(available);
    }
}