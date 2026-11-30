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

        @Param({"a.*b", "^[A-Z]{2}[0-9]{3}$"})
        public String regex;

        @Param({"CASE_INSENSITIVE", "MULTILINE|DOTALL"})
        public String patternFlagsSpec;

        @Param({"true", "false"})
        public boolean useRawMsgValue;

        public java.lang.String[] patternFlags;
        public java.lang.Boolean useRawMsg;
        public org.apache.logging.log4j.core.Filter.Result match;
        public org.apache.logging.log4j.core.Filter.Result mismatch;

        @Setup(Level.Trial)
        public void setup() {
            this.patternFlags = this.patternFlagsSpec.split("\\|");
            this.useRawMsg = java.lang.Boolean.valueOf(this.useRawMsgValue);
            this.match = org.apache.logging.log4j.core.Filter.Result.ACCEPT;
            this.mismatch = org.apache.logging.log4j.core.Filter.Result.DENY;
        }
    }

    @Benchmark
    public void createFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.IllegalArgumentException, java.lang.IllegalAccessException {
        blackhole.consume(state.regex);
        blackhole.consume(state.patternFlags);
        blackhole.consume(state.useRawMsg);
        blackhole.consume(state.match);
        blackhole.consume(state.mismatch);
        org.apache.logging.log4j.core.filter.RegexFilter result = org.apache.logging.log4j.core.filter.RegexFilter.createFilter(
                state.regex,
                state.patternFlags,
                state.useRawMsg,
                state.match,
                state.mismatch);
        blackhole.consume(result);
    }
}