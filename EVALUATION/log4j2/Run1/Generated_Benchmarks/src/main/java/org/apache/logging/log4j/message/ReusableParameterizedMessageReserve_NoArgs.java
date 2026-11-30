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
public class ReusableParameterizedMessageReserve_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int batchSize;

        public java.util.ArrayList<org.apache.logging.log4j.message.ReusableParameterizedMessage> messages;

        @Setup
        public void setup() {
            messages = new java.util.ArrayList<org.apache.logging.log4j.message.ReusableParameterizedMessage>(batchSize);
            for (int i = 0; i < batchSize; i++) {
                messages.add(new org.apache.logging.log4j.message.ReusableParameterizedMessage());
            }
        }
    }

    @Benchmark
    public void reserve(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        for (int i = 0; i < state.batchSize; i++) {
            org.apache.logging.log4j.message.ReusableParameterizedMessage message = state.messages.get(i);
            blackhole.consume(message);
            org.apache.logging.log4j.message.ReusableParameterizedMessage result = message.reserve();
            blackhole.consume(result);
        }
    }
}