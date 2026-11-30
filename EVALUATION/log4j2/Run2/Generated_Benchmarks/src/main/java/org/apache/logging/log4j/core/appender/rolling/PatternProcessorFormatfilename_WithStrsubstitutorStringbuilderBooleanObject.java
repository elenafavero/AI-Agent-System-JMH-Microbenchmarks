package org.apache.logging.log4j.core.appender.rolling;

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
public class PatternProcessorFormatfilename_WithStrsubstitutorStringbuilderBooleanObject {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"logs/app-%d{yyyy-MM-dd-HH-mm-ss}-%i-${suffix}.log", "archive/%d{yyyy/MM/dd}/service-%d{HHmmss}-%i-${suffix}.log.gz"})
        public String pattern;

        @Param({"true", "false"})
        public boolean useCurrentTime;

        @Param({"42", "4096"})
        public int objectValue;

        @Param({"alpha", "production"})
        public String suffixValue;

        public org.apache.logging.log4j.core.appender.rolling.PatternProcessor processor;
        public org.apache.logging.log4j.core.lookup.StrSubstitutor substitutor;
        public java.util.Map<String, String> values;
        public java.lang.StringBuilder buffer;
        public java.lang.Integer objectArg;

        @Setup(Level.Trial)
        public void setup() {
            this.processor = new org.apache.logging.log4j.core.appender.rolling.PatternProcessor(this.pattern);
            this.values = new java.util.HashMap<String, String>();
            this.values.put("suffix", this.suffixValue);
            this.substitutor = new org.apache.logging.log4j.core.lookup.StrSubstitutor(this.values);
            this.buffer = new java.lang.StringBuilder(this.pattern.length() + 64);
            this.objectArg = java.lang.Integer.valueOf(this.objectValue);
        }

        @Setup(Level.Invocation)
        public void prepareInvocation() {
            this.buffer.setLength(0);
        }
    }

    @Benchmark
    public void formatFileName(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.processor);
        blackhole.consume(state.substitutor);
        blackhole.consume(state.buffer);
        blackhole.consume(state.objectArg);
        state.processor.formatFileName(state.substitutor, state.buffer, state.useCurrentTime, state.objectArg);
        blackhole.consume(state.buffer);
        blackhole.consume(state.buffer.toString());
    }
}