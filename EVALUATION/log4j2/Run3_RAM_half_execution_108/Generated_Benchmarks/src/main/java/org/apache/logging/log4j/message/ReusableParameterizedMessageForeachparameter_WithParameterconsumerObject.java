package org.apache.logging.log4j.message;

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

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class ReusableParameterizedMessageForeachparameter_WithParameterconsumerObject {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int parameterCount;

        public org.apache.logging.log4j.message.ReusableParameterizedMessage message;
        public java.lang.String pattern;
        public java.lang.Object[] arguments;
        public org.apache.logging.log4j.message.ParameterConsumer<org.openjdk.jmh.infra.Blackhole> consumer;

        @Setup(Level.Trial)
        public void setup() {
            this.pattern = createPattern(parameterCount);
            this.arguments = createArguments(parameterCount);
            this.consumer = new org.apache.logging.log4j.message.ParameterConsumer<org.openjdk.jmh.infra.Blackhole>() {
                @Override
                public void accept(final java.lang.Object parameter, final int parameterIndex, final org.openjdk.jmh.infra.Blackhole blackhole) {
                    blackhole.consume(parameter);
                    blackhole.consume(parameterIndex);
                }
            };
            this.message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
        }

        @Setup(Level.Invocation)
        public void prepareMessage() {
            this.message.set(this.pattern, this.arguments);
        }

        private static java.lang.String createPattern(final int count) {
            final java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < count; i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append("p").append(i).append("={}");
            }
            return builder.toString();
        }

        private static java.lang.Object[] createArguments(final int count) {
            final java.lang.Object[] values = new java.lang.Object[count];
            for (int i = 0; i < count; i++) {
                values[i] = "value-" + i;
            }
            return values;
        }
    }

    @Benchmark
    public void forEachParameter(final BenchmarkState state, final org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.message);
        blackhole.consume(state.consumer);
        state.message.forEachParameter(state.consumer, blackhole);
    }
}