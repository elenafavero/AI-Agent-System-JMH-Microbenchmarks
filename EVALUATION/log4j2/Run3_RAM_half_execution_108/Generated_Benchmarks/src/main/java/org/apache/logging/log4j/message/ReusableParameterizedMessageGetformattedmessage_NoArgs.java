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
public class ReusableParameterizedMessageGetformattedmessage_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int repeatCount;

        public org.apache.logging.log4j.message.ReusableParameterizedMessage message;
        public String pattern;

        @Setup(Level.Trial)
        public void setup() {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < repeatCount; i++) {
                builder.append("segment").append(i).append(" ");
            }
            pattern = builder.toString();
            message = new org.apache.logging.log4j.message.ReusableParameterizedMessage();
            message.set(pattern);
        }
    }

    @Benchmark
    public void getFormattedMessage(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.message);
        String result = state.message.getFormattedMessage();
        blackhole.consume(result);
    }
}