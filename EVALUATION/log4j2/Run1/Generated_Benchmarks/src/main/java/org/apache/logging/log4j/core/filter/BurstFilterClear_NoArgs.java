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
public class BurstFilterClear_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"32", "256"})
        public int maxBurst;

        public org.apache.logging.log4j.core.filter.BurstFilter filter;
        public org.apache.logging.log4j.core.Filter.Result onMatch;
        public org.apache.logging.log4j.core.Filter.Result onMismatch;
        public org.apache.logging.log4j.Level filterLevel;
        public String messageText;

        @Setup
        public void setup() {
            this.onMatch = org.apache.logging.log4j.core.Filter.Result.NEUTRAL;
            this.onMismatch = org.apache.logging.log4j.core.Filter.Result.DENY;
            this.filterLevel = org.apache.logging.log4j.Level.INFO;
            this.messageText = "benchmark-message";
            this.filter = org.apache.logging.log4j.core.filter.BurstFilter.newBuilder()
                    .setLevel(this.filterLevel)
                    .setRate((float) this.maxBurst)
                    .setMaxBurst((long) this.maxBurst)
                    .setOnMatch(this.onMatch)
                    .setOnMismatch(this.onMismatch)
                    .build();
            refill();
        }

        @Setup(Level.Invocation)
        public void refill() {
            for (int i = 0; i < this.maxBurst; i++) {
                this.filter.filter((org.apache.logging.log4j.core.Logger) null, this.filterLevel, (org.apache.logging.log4j.Marker) null, this.messageText);
            }
        }
    }

    @Benchmark
    public void clear(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.filter);
        state.filter.clear();
        blackhole.consume(state.filter);
    }
}