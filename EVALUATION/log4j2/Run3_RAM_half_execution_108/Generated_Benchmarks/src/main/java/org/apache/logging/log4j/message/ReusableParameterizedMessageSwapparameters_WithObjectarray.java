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
        public java.lang.Object[] sourceArguments;
        public java.lang.Object[] replacement;
        public java.lang.String pattern;

        @Setup(Level.Trial)
        public void setupTrial() {
            this.message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
            this.sourceArguments = new java.lang.Object[argCount];
            java.lang.StringBuilder patternBuilder = new java.lang.StringBuilder();
            for (int i = 0; i < argCount; i++) {
                this.sourceArguments[i] = "value-" + i;
                if (i > 0) {
                    patternBuilder.append(' ');
                }
                patternBuilder.append("{}");
            }
            this.pattern = patternBuilder.toString();
            this.replacement = new java.lang.Object[replacementLength];
            for (int i = 0; i < replacementLength; i++) {
                this.replacement[i] = "replacement-" + i;
            }
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            for (int i = 0; i < replacement.length; i++) {
                replacement[i] = "replacement-" + i;
            }
            message.set(pattern, sourceArguments);
        }
    }

    @Benchmark
    public void swapParameters(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        blackhole.consume(state.message);
        blackhole.consume(state.replacement);
        java.lang.Object[] result = state.message.swapParameters(state.replacement);
        blackhole.consume(result);
        blackhole.consume(result.length);
        if (result.length > 0) {
            blackhole.consume(result[0]);
        }
        if (state.replacement.length > 0) {
            blackhole.consume(state.replacement[0]);
        }
    }
}