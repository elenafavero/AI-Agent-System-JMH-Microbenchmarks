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
public class RegexFilterCreatefilter_WithStringStringarrayBooleanResultResult {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"alpha.*beta", "(INFO|WARN|ERROR)-[0-9]{2,4}"})
        public String regex;

        @Param({"true", "false"})
        public boolean useRawMsg;

        @Param({"1", "3"})
        public int flagCount;

        public String[] patternFlags;
        public org.apache.logging.log4j.core.Filter.Result matchResult;
        public org.apache.logging.log4j.core.Filter.Result mismatchResult;
        public java.lang.Boolean useRawMsgBoxed;

        @Setup(Level.Trial)
        public void setup() {
            this.useRawMsgBoxed = java.lang.Boolean.valueOf(useRawMsg);
            this.matchResult = org.apache.logging.log4j.core.Filter.Result.ACCEPT;
            this.mismatchResult = org.apache.logging.log4j.core.Filter.Result.DENY;
            if (flagCount == 1) {
                this.patternFlags = new String[] {"CASE_INSENSITIVE"};
            } else {
                this.patternFlags = new String[] {"CASE_INSENSITIVE", "MULTILINE", "DOTALL"};
            }
        }
    }

    @Benchmark
    public void createFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole)
            throws java.lang.IllegalArgumentException, java.lang.IllegalAccessException {
        String regex = state.regex;
        String[] patternFlags = state.patternFlags;
        java.lang.Boolean useRawMsg = state.useRawMsgBoxed;
        org.apache.logging.log4j.core.Filter.Result match = state.matchResult;
        org.apache.logging.log4j.core.Filter.Result mismatch = state.mismatchResult;

        blackhole.consume(regex);
        blackhole.consume(patternFlags);
        blackhole.consume(useRawMsg);
        blackhole.consume(match);
        blackhole.consume(mismatch);

        org.apache.logging.log4j.core.filter.RegexFilter result =
                org.apache.logging.log4j.core.filter.RegexFilter.createFilter(
                        regex,
                        patternFlags,
                        useRawMsg,
                        match,
                        mismatch);

        blackhole.consume(result);
    }
}