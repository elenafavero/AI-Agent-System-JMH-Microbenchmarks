package org.apache.logging.log4j.core.lookup;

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
public class StrSubstitutorReplace_WithStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int variableCount;

        public org.apache.logging.log4j.core.lookup.StrSubstitutor substitutor;
        public java.lang.StringBuilder source;
        public java.util.Map<java.lang.String, java.lang.String> values;
        public java.lang.String prefix;
        public java.lang.String suffix;
        public java.lang.String textFragment;
        public java.lang.String valuePrefix;

        @Setup
        public void setup() {
            prefix = "${";
            suffix = "}";
            textFragment = " segment ";
            valuePrefix = "value-";
            values = new java.util.HashMap<java.lang.String, java.lang.String>(variableCount * 2);
            java.lang.StringBuilder builder = new java.lang.StringBuilder(variableCount * 24);
            for (int i = 0; i < variableCount; i++) {
                java.lang.String key = "key" + i;
                java.lang.String value = valuePrefix + i + textFragment + (i + 1);
                values.put(key, value);
                builder.append(textFragment);
                builder.append(prefix);
                builder.append(key);
                builder.append(suffix);
                builder.append('-');
                builder.append(i);
            }
            source = builder;
            substitutor = new org.apache.logging.log4j.core.lookup.StrSubstitutor(values);
        }
    }

    @Benchmark
    public void replace(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.substitutor);
        blackhole.consume(state.source);
        java.lang.String result = state.substitutor.replace(state.source);
        blackhole.consume(result);
    }
}