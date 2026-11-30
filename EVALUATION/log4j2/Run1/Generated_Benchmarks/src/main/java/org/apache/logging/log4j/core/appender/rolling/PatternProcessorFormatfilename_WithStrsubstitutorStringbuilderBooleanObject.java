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

        @Param({"logs/app-%d{yyyy-MM-dd-HH}.log", "archive/%d{yyyy-MM-dd}/app-%i.log.gz"})
        public String pattern;

        @Param({"true", "false"})
        public boolean useCurrentTime;

        @Param({"7", "123"})
        public int indexValue;

        @Param({"64", "256"})
        public int builderCapacity;

        public org.apache.logging.log4j.core.appender.rolling.PatternProcessor processor;
        public org.apache.logging.log4j.core.lookup.StrSubstitutor substitutor;
        public java.lang.StringBuilder buffer;
        public java.lang.Object objectValue;

        @Setup(Level.Trial)
        public void setup() {
            processor = new org.apache.logging.log4j.core.appender.rolling.PatternProcessor(pattern);
            substitutor = new org.apache.logging.log4j.core.lookup.StrSubstitutor();
            buffer = new java.lang.StringBuilder(builderCapacity);
            objectValue = java.lang.Integer.valueOf(indexValue);
        }

        @Setup(Level.Invocation)
        public void prepare() {
            buffer.setLength(0);
            if (buffer.capacity() < builderCapacity) {
                buffer = new java.lang.StringBuilder(builderCapacity);
            }
            objectValue = java.lang.Integer.valueOf(indexValue);
        }
    }

    @Benchmark
    public void benchmarkFormatFileName(
            BenchmarkState state,
            org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.processor);
        blackhole.consume(state.substitutor);
        blackhole.consume(state.buffer);
        blackhole.consume(state.objectValue);
        state.processor.formatFileName(state.substitutor, state.buffer, state.useCurrentTime, state.objectValue);
        blackhole.consume(state.buffer);
        blackhole.consume(state.buffer.toString());
    }
}