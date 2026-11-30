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
public class MapMessageWith_WithStringObject {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int initialEntries;

        public org.apache.logging.log4j.message.MapMessage<?, Object> message;
        public String candidateKey;
        public Object value;

        @Setup
        public void setup() {
            org.apache.logging.log4j.message.MapMessage<?, Object> prepared =
                    new org.apache.logging.log4j.message.MapMessage<>();
            for (int i = 0; i < initialEntries; i++) {
                prepared = (org.apache.logging.log4j.message.MapMessage<?, Object>)
                        prepared.with("existingKey" + i, Integer.valueOf(i));
            }
            message = prepared;
            candidateKey = "candidateKey" + initialEntries;
            value = Integer.valueOf(initialEntries * 31 + 7);
        }
    }

    @Benchmark
    public void with(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.message.MapMessage<?, Object> result =
                (org.apache.logging.log4j.message.MapMessage<?, Object>) state.message.with(state.candidateKey, state.value);
        blackhole.consume(result);
    }
}