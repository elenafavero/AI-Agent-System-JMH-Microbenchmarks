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
public class ParameterizedMessageFactoryNewmessage_WithStringObjectObject {

    @State(Scope.Thread)
    public static class BenchmarkState {
        public org.apache.logging.log4j.message.ParameterizedMessageFactory factory;
        public String pattern;
        public Object p0;
        public Object p1;

        @Param({"16", "64"})
        public int size;

        @Setup(Level.Trial)
        public void setup() {
            factory = new org.apache.logging.log4j.message.ParameterizedMessageFactory();
        }

        @Setup(Level.Iteration)
        public void prepareInputs() {
            StringBuilder builder = new StringBuilder(size + 32);
            builder.append("prefix ");
            for (int i = 0; i < size; i++) {
                builder.append((char) ('a' + (i % 26)));
            }
            builder.append(" {} {}");
            pattern = builder.toString();
            p0 = java.lang.Integer.valueOf(size);
            p1 = "value-" + size;
        }
    }

    @Benchmark
    public void newMessage(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.message.Message message =
                state.factory.newMessage(state.pattern, state.p0, state.p1);
        blackhole.consume(state.pattern);
        blackhole.consume(state.p0);
        blackhole.consume(state.p1);
        blackhole.consume(message);
    }
}