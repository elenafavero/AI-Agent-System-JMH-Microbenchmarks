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
public class StrSubstitutorReplace_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int variableCount;

        public java.util.Map<java.lang.String, java.lang.String> values;
        public org.apache.logging.log4j.core.lookup.StrSubstitutor substitutor;
        public java.lang.String source;

        @Setup(Level.Trial)
        public void setup() {
            values = new java.util.HashMap<java.lang.String, java.lang.String>();
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < variableCount; i++) {
                java.lang.String key = "key" + i;
                java.lang.String value = "value" + i + "_segment_" + variableCount;
                values.put(key, value);
                builder.append("prefix_");
                builder.append("${").append(key).append("}");
                builder.append("_middle_");
                builder.append("${").append(key).append("}");
                builder.append("_suffix_");
            }
            source = builder.toString();
            substitutor = new org.apache.logging.log4j.core.lookup.StrSubstitutor(values);
        }
    }

    @Benchmark
    public void replace(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String input = state.source;
        blackhole.consume(input);
        org.apache.logging.log4j.core.lookup.StrSubstitutor substitutor = state.substitutor;
        blackhole.consume(substitutor);
        java.lang.String result = substitutor.replace(input);
        blackhole.consume(result);
    }
}