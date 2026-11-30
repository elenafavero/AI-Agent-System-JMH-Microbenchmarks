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
public class ReusableParameterizedMessageMemento_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"2", "8"})
        public int placeholderCount;

        public String messagePattern;
        public Object[] arguments;
        public org.apache.logging.log4j.message.ReusableParameterizedMessage message;

        @Setup(Level.Iteration)
        public void setup() {
            StringBuilder patternBuilder = new StringBuilder();
            Object[] args = new Object[placeholderCount];
            for (int i = 0; i < placeholderCount; i++) {
                if (i > 0) {
                    patternBuilder.append(' ');
                }
                patternBuilder.append("value").append(i).append("={}");
                args[i] = "payload-" + i;
            }
            messagePattern = patternBuilder.toString();
            arguments = args;
            message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
        }
    }

    @Benchmark
    public void memento(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.message.set(state.messagePattern, state.arguments);
        blackhole.consume(state.message);
        org.apache.logging.log4j.message.Message result = state.message.memento();
        blackhole.consume(result);
        blackhole.consume(result.getFormattedMessage());
        blackhole.consume(result.getParameters());
        blackhole.consume(result.getThrowable());
    }
}