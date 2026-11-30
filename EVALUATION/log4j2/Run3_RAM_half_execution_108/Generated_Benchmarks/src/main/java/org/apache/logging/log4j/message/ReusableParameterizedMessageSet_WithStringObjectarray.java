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
public class ReusableParameterizedMessageSet_WithStringObjectarray {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100"})
        public int argCount;

        public java.lang.String messagePattern;
        public java.lang.Object[] arguments;
        public org.apache.logging.log4j.message.ReusableParameterizedMessage message;

        @Setup(Level.Trial)
        public void setup() {
            this.message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < argCount; i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append("value").append(i).append("={}");
            }
            this.messagePattern = builder.toString();
            this.arguments = new java.lang.Object[argCount];
            for (int i = 0; i < argCount; i++) {
                this.arguments[i] = java.lang.Integer.valueOf(i + argCount);
            }
        }
    }

    @Benchmark
    public void benchmarkSet(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.messagePattern);
        blackhole.consume(state.arguments);
        org.apache.logging.log4j.message.ReusableParameterizedMessage result =
                state.message.set(state.messagePattern, state.arguments);
        blackhole.consume(result);
    }
}