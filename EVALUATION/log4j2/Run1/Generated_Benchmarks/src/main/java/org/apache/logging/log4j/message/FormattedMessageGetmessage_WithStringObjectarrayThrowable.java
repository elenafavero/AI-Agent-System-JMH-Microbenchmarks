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
public class FormattedMessageGetmessage_WithStringObjectarrayThrowable {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"messageFormat", "parameterized", "stringFormat"})
        public String patternKind;

        @Param({"2", "8"})
        public int argCount;

        public java.lang.String msgPattern;
        public java.lang.Object[] args;
        public java.lang.Throwable throwable;
        public org.apache.logging.log4j.message.FormattedMessage formattedMessage;

        @Setup(Level.Trial)
        public void setup() {
            this.throwable = new java.lang.IllegalStateException("benchmark-exception");
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            this.msgPattern = createPattern(patternKind, argCount);
            this.args = createArgs(argCount);
            this.formattedMessage = new org.apache.logging.log4j.message.FormattedMessage(this.msgPattern, this.args, this.throwable);
        }

        private static java.lang.String createPattern(java.lang.String kind, int count) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            if ("messageFormat".equals(kind)) {
                for (int i = 0; i < count; i++) {
                    if (i > 0) {
                        builder.append(" | ");
                    }
                    builder.append("arg").append(i).append("={").append(i).append("}");
                }
                return builder.toString();
            }
            if ("parameterized".equals(kind)) {
                for (int i = 0; i < count; i++) {
                    if (i > 0) {
                        builder.append(" | ");
                    }
                    builder.append("arg").append(i).append("={}");
                }
                return builder.toString();
            }
            for (int i = 0; i < count; i++) {
                if (i > 0) {
                    builder.append(" | ");
                }
                builder.append("arg").append(i).append("=%s");
            }
            return builder.toString();
        }

        private static java.lang.Object[] createArgs(int count) {
            java.lang.Object[] values = new java.lang.Object[count];
            for (int i = 0; i < count; i++) {
                if ((i & 1) == 0) {
                    values[i] = java.lang.Integer.valueOf(100 + i);
                } else {
                    values[i] = "value-" + i;
                }
            }
            return values;
        }
    }

    @Benchmark
    public void getMessage(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.msgPattern);
        blackhole.consume(state.args);
        blackhole.consume(state.throwable);
        blackhole.consume(state.formattedMessage);
        org.apache.logging.log4j.message.Message result =
                state.formattedMessage.getMessage(state.msgPattern, state.args, state.throwable);
        blackhole.consume(result);
    }
}