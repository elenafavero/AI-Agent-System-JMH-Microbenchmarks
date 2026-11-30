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
public class ReusableMessageFactoryNewmessage_WithStringObject {

    @State(Scope.Thread)
    public static class BenchmarkState {
        public org.apache.logging.log4j.message.ReusableMessageFactory factory;

        @Param({"16", "128"})
        public int messageLength;

        @Param({"32", "256"})
        public int objectLength;

        public String messagePattern;
        public String argumentValue;

        @Setup(Level.Trial)
        public void setup() {
            factory = new org.apache.logging.log4j.message.ReusableMessageFactory();
            messagePattern = createPattern(messageLength);
            argumentValue = createValue(objectLength);
        }

        private String createPattern(int length) {
            StringBuilder builder = new StringBuilder(length + 4);
            builder.append("x{}");
            while (builder.length() < length) {
                builder.append('m');
            }
            return builder.toString();
        }

        private String createValue(int length) {
            StringBuilder builder = new StringBuilder(length);
            while (builder.length() < length) {
                builder.append('v');
            }
            return builder.toString();
        }
    }

    @Benchmark
    public void newMessage(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.message.Message message =
                state.factory.newMessage(state.messagePattern, state.argumentValue);
        blackhole.consume(message);
        blackhole.consume(message.getFormattedMessage());
        blackhole.consume(message.getFormat());
        blackhole.consume(message.getParameters());
    }
}