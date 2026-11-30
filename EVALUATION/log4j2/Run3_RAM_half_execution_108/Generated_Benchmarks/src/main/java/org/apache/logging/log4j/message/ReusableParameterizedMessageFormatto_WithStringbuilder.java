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
public class ReusableParameterizedMessageFormatto_WithStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"3", "10"})
        public int paramCount;

        public org.apache.logging.log4j.message.ReusableParameterizedMessage message;
        public java.lang.StringBuilder builder;
        public java.lang.String pattern;
        public java.lang.Object[] arguments;

        @Setup
        public void setup() {
            this.message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
            this.builder = new java.lang.StringBuilder(256);
            this.arguments = new java.lang.Object[this.paramCount];
            java.lang.StringBuilder patternBuilder = new java.lang.StringBuilder(this.paramCount * 12);
            for (int i = 0; i < this.paramCount; i++) {
                if (i > 0) {
                    patternBuilder.append(' ');
                }
                patternBuilder.append("value").append(i).append('=').append('{').append('}');
                this.arguments[i] = java.lang.Integer.valueOf((i + 1) * 17);
            }
            this.pattern = patternBuilder.toString();
        }

        @Setup(Level.Invocation)
        public void prepareMessage() {
            this.message.set(this.pattern, this.arguments);
        }
    }

    @Benchmark
    public void formatTo(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.builder.setLength(0);
        blackhole.consume(state.builder);
        state.message.formatTo(state.builder);
        blackhole.consume(state.builder);
        blackhole.consume(state.builder.length());
    }
}