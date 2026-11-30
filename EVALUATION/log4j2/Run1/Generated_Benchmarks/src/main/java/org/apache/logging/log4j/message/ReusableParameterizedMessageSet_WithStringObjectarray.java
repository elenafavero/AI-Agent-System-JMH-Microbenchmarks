package org.apache.logging.log4j.message;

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
public class ReusableParameterizedMessageSet_WithStringObjectarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int argCount;

        public java.lang.String messagePattern;
        public java.lang.Object[] arguments;
        public org.apache.logging.log4j.message.ReusableParameterizedMessage message;

        @Setup
        public void setup() {
            this.messagePattern = buildPattern(argCount);
            this.arguments = buildArguments(argCount);
            this.message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
        }

        private static java.lang.String buildPattern(int count) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < count; i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append("value").append(i).append("={}");
            }
            return builder.toString();
        }

        private static java.lang.Object[] buildArguments(int count) {
            java.lang.Object[] values = new java.lang.Object[count];
            for (int i = 0; i < count; i++) {
                values[i] = java.lang.Integer.valueOf(i + 1);
            }
            return values;
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.message.ReusableParameterizedMessage result =
                state.message.set(state.messagePattern, state.arguments);
        blackhole.consume(result);
        blackhole.consume(result.getFormattedMessage());
        blackhole.consume(result.getParameters());
        blackhole.consume(result.getThrowable());
    }
}