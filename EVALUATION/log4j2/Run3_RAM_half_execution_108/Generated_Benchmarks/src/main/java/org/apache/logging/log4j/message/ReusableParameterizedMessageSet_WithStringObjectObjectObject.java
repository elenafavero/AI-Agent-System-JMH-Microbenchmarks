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
public class ReusableParameterizedMessageSet_WithStringObjectObjectObject {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"3", "12"})
        public int placeholderCount;

        public org.apache.logging.log4j.message.ReusableParameterizedMessage message;
        public java.lang.String messagePattern;
        public java.lang.Object p0;
        public java.lang.Object p1;
        public java.lang.Object p2;

        @Setup(Level.Trial)
        public void setup() {
            message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
            p0 = java.lang.Integer.valueOf(123);
            p1 = "value-456";
            p2 = new java.util.ArrayList<java.lang.String>(java.util.Arrays.asList("alpha", "beta", "gamma"));

            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < placeholderCount; i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                if (i == 0) {
                    builder.append("first={}");
                } else if (i == 1) {
                    builder.append("second={}");
                } else if (i == 2) {
                    builder.append("third={}");
                } else {
                    builder.append("extra").append(i).append("={}");
                }
            }
            messagePattern = builder.toString();
        }
    }

    @Benchmark
    public void benchmarkSet(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.message.ReusableParameterizedMessage result =
                state.message.set(state.messagePattern, state.p0, state.p1, state.p2);
        blackhole.consume(result);
        blackhole.consume(state.messagePattern);
        blackhole.consume(state.p0);
        blackhole.consume(state.p1);
        blackhole.consume(state.p2);
        blackhole.consume(result.getFormattedMessage());
        blackhole.consume(result.getParameters());
        blackhole.consume(result.getThrowable());
    }
}