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
public class StrSubstitutorReplace_WithChararray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int variableCount;

        public org.apache.logging.log4j.core.lookup.StrSubstitutor substitutor;
        public char[] source;
        public java.util.Map<String, String> values;
        public String template;

        @Setup(Level.Trial)
        public void setup() {
            values = new java.util.HashMap<String, String>();
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < variableCount; i++) {
                String key = "key" + i;
                String value = "value" + i + "_payload";
                values.put(key, value);
                builder.append("prefix").append(i).append('=').append("${").append(key).append("}");
                builder.append(";middle").append(i).append('=').append("${").append(key).append("}");
                builder.append(";suffix").append(i).append('=').append("${").append(key).append("};");
            }
            template = builder.toString();
            source = template.toCharArray();
            substitutor = new org.apache.logging.log4j.core.lookup.StrSubstitutor(values);
        }
    }

    @Benchmark
    public void replace(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.substitutor);
        blackhole.consume(state.values);
        blackhole.consume(state.template);
        blackhole.consume(state.source);
        String result = state.substitutor.replace(state.source);
        blackhole.consume(result);
    }
}