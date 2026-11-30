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
public class MarkerFilterCreatefilter_WithStringResultResult {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"ACCEPT", "DENY"})
        public String matchName;

        @Param({"DENY", "NEUTRAL"})
        public String mismatchName;

        @Param({"MARKER_A", "MARKER_B"})
        public String marker;

        public org.apache.logging.log4j.core.Filter.Result match;
        public org.apache.logging.log4j.core.Filter.Result mismatch;

        @Setup
        public void setup() {
            match = org.apache.logging.log4j.core.Filter.Result.valueOf(matchName);
            mismatch = org.apache.logging.log4j.core.Filter.Result.valueOf(mismatchName);
        }
    }

    @Benchmark
    public void createFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.marker);
        blackhole.consume(state.match);
        blackhole.consume(state.mismatch);
        org.apache.logging.log4j.core.filter.MarkerFilter result =
                org.apache.logging.log4j.core.filter.MarkerFilter.createFilter(
                        state.marker,
                        state.match,
                        state.mismatch);
        blackhole.consume(result);
    }
}