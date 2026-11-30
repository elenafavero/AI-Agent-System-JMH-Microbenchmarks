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
public class MapMessageGetformattedmessage_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int entryCount;

        public org.apache.logging.log4j.message.MapMessage<?, java.lang.Object> mapMessage;

        @Setup(Level.Trial)
        public void setup() {
            java.util.Map<java.lang.String, java.lang.Object> data = new java.util.TreeMap<>();
            for (int i = 0; i < entryCount; i++) {
                java.lang.String key = "key" + i;
                java.lang.String value = "value" + (i * 31 + entryCount);
                data.put(key, value);
            }
            mapMessage = new org.apache.logging.log4j.message.MapMessage<>(data);
        }
    }

    @Benchmark
    public void getFormattedMessage(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String result = state.mapMessage.getFormattedMessage();
        blackhole.consume(result);
    }
}