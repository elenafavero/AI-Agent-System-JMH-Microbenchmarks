package org.apache.logging.log4j.message;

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

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class ReusableParameterizedMessageSet_WithStringObjectObject {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "128"})
        public int size;

        public java.lang.String messagePattern;
        public java.lang.Object p0;
        public java.lang.Object p1;
        public org.apache.logging.log4j.message.ReusableParameterizedMessage message;

        @Setup
        public void setup() {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < size; i++) {
                builder.append("segment").append(i).append('-');
            }
            builder.append("{}").append('-');
            for (int i = 0; i < size; i++) {
                builder.append("middle").append(i).append('-');
            }
            builder.append("{}").append('-');
            for (int i = 0; i < size; i++) {
                builder.append("tail").append(i).append('-');
            }
            messagePattern = builder.toString();
            p0 = java.lang.Integer.valueOf(size);
            p1 = "value-" + size;
            message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
        }
    }

    @Benchmark
    public void benchmarkSet(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.message.ReusableParameterizedMessage result =
                state.message.set(state.messagePattern, state.p0, state.p1);
        blackhole.consume(state.messagePattern);
        blackhole.consume(state.p0);
        blackhole.consume(state.p1);
        blackhole.consume(result);
    }
}