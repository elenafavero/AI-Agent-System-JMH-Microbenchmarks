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
public class ParameterizedMessageFactoryNewmessage_WithStringObject {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"8", "64"})
        public int size;

        public org.apache.logging.log4j.message.ParameterizedMessageFactory factory;
        public String message;
        public Object parameter;

        @Setup
        public void setup() {
            factory = new org.apache.logging.log4j.message.ParameterizedMessageFactory();
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < size; i++) {
                builder.append("value").append(i).append(" {} ");
            }
            message = builder.toString();
            parameter = java.util.UUID.randomUUID().toString() + size;
        }
    }

    @Benchmark
    public void newMessage(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.factory);
        blackhole.consume(state.message);
        blackhole.consume(state.parameter);
        org.apache.logging.log4j.message.Message result = state.factory.newMessage(state.message, state.parameter);
        blackhole.consume(result);
        blackhole.consume(result.getFormattedMessage());
    }
}