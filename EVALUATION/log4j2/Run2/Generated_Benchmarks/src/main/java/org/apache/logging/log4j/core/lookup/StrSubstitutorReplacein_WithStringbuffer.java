package org.apache.logging.log4j.core.lookup;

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
public class StrSubstitutorReplacein_WithStringbuffer {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int variableCount;

        public org.apache.logging.log4j.core.lookup.StrSubstitutor substitutor;
        public java.lang.String template;
        public java.lang.StringBuffer source;

        @Setup(Level.Trial)
        public void setup() {
            java.util.Map<java.lang.String, java.lang.String> values = new java.util.HashMap<java.lang.String, java.lang.String>();
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < variableCount; i++) {
                java.lang.String key = "key" + i;
                java.lang.String value = "value" + i + "_payload_" + (i * 31 + 7);
                values.put(key, value);
                builder.append("prefix").append(i).append('=').append("${").append(key).append("}").append(';');
            }
            template = builder.toString();
            substitutor = new org.apache.logging.log4j.core.lookup.StrSubstitutor(values);
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            source = new java.lang.StringBuffer(template);
        }
    }

    @Benchmark
    public void replaceIn(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.StringBuffer source = state.source;
        boolean replaced = state.substitutor.replaceIn(source);
        blackhole.consume(replaced);
        blackhole.consume(source);
    }
}