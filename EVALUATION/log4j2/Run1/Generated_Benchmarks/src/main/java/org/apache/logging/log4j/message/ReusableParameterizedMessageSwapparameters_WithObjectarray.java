package org.apache.logging.log4j.message;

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
public class ReusableParameterizedMessageSwapparameters_WithObjectarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"5", "12"})
        public int argCount;

        @Param({"8", "16"})
        public int replacementLength;

        public org.apache.logging.log4j.message.ReusableParameterizedMessage message;
        public java.lang.String pattern;
        public java.lang.Object[] arguments;
        public java.lang.Object[] replacement;

        @Setup(Level.Iteration)
        public void setup() {
            message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
            arguments = new java.lang.Object[argCount];
            for (int i = 0; i < argCount; i++) {
                arguments[i] = "value-" + i;
            }
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < argCount; i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append("{}");
            }
            pattern = builder.toString();
            replacement = new java.lang.Object[replacementLength];
        }

        @Setup(Level.Invocation)
        public void prepareInvocation() {
            message.set(pattern, arguments);
            for (int i = 0; i < replacement.length; i++) {
                replacement[i] = "replacement-" + i;
            }
        }
    }

    @Benchmark
    public void swapParameters(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.message);
        blackhole.consume(state.replacement);
        java.lang.Object[] result = state.message.swapParameters(state.replacement);
        blackhole.consume(result);
        for (java.lang.Object value : result) {
            blackhole.consume(value);
        }
    }
}