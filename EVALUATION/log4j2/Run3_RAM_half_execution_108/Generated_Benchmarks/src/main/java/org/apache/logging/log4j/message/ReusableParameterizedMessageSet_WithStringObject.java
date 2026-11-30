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
public class ReusableParameterizedMessageSet_WithStringObject {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "8"})
        public int placeholderCount;

        public java.lang.String messagePattern;
        public java.lang.Object argument;
        public org.apache.logging.log4j.message.ReusableParameterizedMessage message;

        @Setup(Level.Trial)
        public void setup() {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < placeholderCount; i++) {
                if (i > 0) {
                    builder.append(" :: ");
                }
                builder.append("segment").append(i).append("={}");
            }
            this.messagePattern = builder.toString();
            this.argument = "value-" + placeholderCount;
            this.message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
        }
    }

    @Benchmark
    public void benchmarkSet(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.message.ReusableParameterizedMessage result =
                state.message.set(state.messagePattern, state.argument);
        blackhole.consume(state.messagePattern);
        blackhole.consume(state.argument);
        blackhole.consume(result);
        blackhole.consume(result.getFormattedMessage());
        blackhole.consume(result.getParameters());
        blackhole.consume(result.getThrowable());
    }
}