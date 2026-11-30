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
public class ReusableParameterizedMessageGetformattedmessage_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"4", "16"})
        public int placeholderCount;

        public java.lang.String messagePattern;
        public java.lang.String[] values;
        public org.apache.logging.log4j.message.ReusableParameterizedMessage message;

        @Setup(Level.Trial)
        public void setup() {
            java.lang.StringBuilder patternBuilder = new java.lang.StringBuilder();
            java.lang.String[] generatedValues = new java.lang.String[placeholderCount];
            for (int i = 0; i < placeholderCount; i++) {
                if (i > 0) {
                    patternBuilder.append(" | ");
                }
                patternBuilder.append("segment").append(i).append("={}");
                generatedValues[i] = "value-" + i + "-payload";
            }
            this.messagePattern = patternBuilder.toString();
            this.values = generatedValues;
            this.message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
        }

        @Setup(Level.Invocation)
        public void prepareMessage() {
            this.message.set(this.messagePattern, (java.lang.Object[]) this.values);
        }
    }

    @Benchmark
    public void getFormattedMessage(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String result = state.message.getFormattedMessage();
        blackhole.consume(result);
        blackhole.consume(state.message);
    }
}