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
public class ReusableParameterizedMessageForeachparameter_WithParameterconsumerObject {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public org.apache.logging.log4j.message.ReusableParameterizedMessage message;
        public org.apache.logging.log4j.message.ParameterConsumer<org.openjdk.jmh.infra.Blackhole> consumer;
        public java.lang.String pattern;
        public java.lang.Object[] arguments;

        @Setup(Level.Trial)
        public void setup() {
            pattern = createPattern(itemCount);
            arguments = createArguments(itemCount);
            message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
            message.set(pattern, arguments);
            consumer = new org.apache.logging.log4j.message.ParameterConsumer<org.openjdk.jmh.infra.Blackhole>() {
                @Override
                public void accept(java.lang.Object parameter, int parameterIndex, org.openjdk.jmh.infra.Blackhole blackhole) {
                    blackhole.consume(parameter);
                    blackhole.consume(parameterIndex);
                }
            };
        }

        private static java.lang.String createPattern(int count) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder(count * 4);
            for (int i = 0; i < count; i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append('{').append('}');
            }
            return builder.toString();
        }

        private static java.lang.Object[] createArguments(int count) {
            java.lang.Object[] values = new java.lang.Object[count];
            for (int i = 0; i < count; i++) {
                values[i] = "value-" + i;
            }
            return values;
        }
    }

    @Benchmark
    public void forEachParameter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.message);
        blackhole.consume(state.consumer);
        blackhole.consume(state.pattern);
        blackhole.consume(state.arguments);
        state.message.forEachParameter(state.consumer, blackhole);
    }
}