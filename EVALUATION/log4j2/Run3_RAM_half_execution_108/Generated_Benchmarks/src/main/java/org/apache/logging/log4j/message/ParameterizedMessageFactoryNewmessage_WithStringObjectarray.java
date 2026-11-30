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
public class ParameterizedMessageFactoryNewmessage_WithStringObjectarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"2", "8"})
        public int paramCount;

        public org.apache.logging.log4j.message.ParameterizedMessageFactory factory;
        public java.lang.String message;
        public java.lang.Object[] params;

        @Setup(Level.Trial)
        public void setup() {
            factory = new org.apache.logging.log4j.message.ParameterizedMessageFactory();
            message = buildMessage(paramCount);
            params = buildParams(paramCount);
        }

        private java.lang.String buildMessage(int count) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < count; i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append("value").append(i).append("={}");
            }
            return builder.toString();
        }

        private java.lang.Object[] buildParams(int count) {
            java.lang.Object[] values = new java.lang.Object[count];
            for (int i = 0; i < count; i++) {
                values[i] = java.lang.Integer.valueOf(i + 11);
            }
            return values;
        }
    }

    @Benchmark
    public void newMessage(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String message = state.message;
        java.lang.Object[] params = state.params;
        blackhole.consume(message);
        blackhole.consume(params);
        for (java.lang.Object param : params) {
            blackhole.consume(param);
        }
        org.apache.logging.log4j.message.Message result = state.factory.newMessage(message, params);
        blackhole.consume(result);
        blackhole.consume(result.getFormattedMessage());
        blackhole.consume(result.getParameters());
    }
}