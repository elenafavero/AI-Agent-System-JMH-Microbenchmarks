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
public class PatternProcessorFormatfilename_WithStrsubstitutorStringbuilderObject {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"8", "32"})
        public int tokenCount;

        public java.lang.String pattern;
        public PatternProcessor patternProcessor;
        public org.apache.logging.log4j.core.lookup.StrSubstitutor substitutor;
        public java.lang.StringBuilder buffer;
        public java.lang.Object object;
        public java.util.Map<java.lang.String, java.lang.String> values;

        @Setup(Level.Trial)
        public void setup() {
            this.values = new java.util.HashMap<java.lang.String, java.lang.String>();
            final java.lang.StringBuilder patternBuilder = new java.lang.StringBuilder();
            patternBuilder.append("logs/");
            for (int i = 0; i < tokenCount; i++) {
                final java.lang.String key = "key" + i;
                this.values.put(key, "value" + i);
                patternBuilder.append("${").append(key).append("}/");
            }
            patternBuilder.append("app-%d{yyyy-MM-dd-HH-mm-ss-SSS}-%i.log");
            this.pattern = patternBuilder.toString();
            this.patternProcessor = new PatternProcessor(this.pattern);
            this.substitutor = new org.apache.logging.log4j.core.lookup.StrSubstitutor(this.values);
            this.buffer = new java.lang.StringBuilder(this.pattern.length() + this.tokenCount * 8);
            this.object = java.lang.Integer.valueOf(this.tokenCount * 17 + 3);
        }

        @Setup(Level.Invocation)
        public void resetBuffer() {
            this.buffer.setLength(0);
        }
    }

    @Benchmark
    public void formatFileName(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.patternProcessor);
        blackhole.consume(state.substitutor);
        blackhole.consume(state.buffer);
        blackhole.consume(state.object);
        state.patternProcessor.formatFileName(state.substitutor, state.buffer, state.object);
        blackhole.consume(state.buffer);
        blackhole.consume(state.buffer.toString());
    }
}