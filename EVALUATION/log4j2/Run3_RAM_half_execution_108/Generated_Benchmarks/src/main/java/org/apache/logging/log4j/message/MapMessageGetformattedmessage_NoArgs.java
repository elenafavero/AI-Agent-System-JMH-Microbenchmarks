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

        public org.apache.logging.log4j.message.MapMessage<?, java.lang.String> mapMessage;
        public java.util.Map<java.lang.String, java.lang.String> sourceMap;
        public java.lang.String keyPrefix;
        public java.lang.String valuePrefix;

        @Setup(Level.Trial)
        public void setup() {
            keyPrefix = new java.lang.String("key");
            valuePrefix = new java.lang.String("value");
            sourceMap = new java.util.TreeMap<>();
            for (int i = 0; i < entryCount; i++) {
                java.lang.String key = keyPrefix + i;
                java.lang.String value = valuePrefix + i;
                sourceMap.put(key, value);
            }
            mapMessage = new org.apache.logging.log4j.message.MapMessage<>(sourceMap);
        }
    }

    @Benchmark
    public void getFormattedMessage(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.mapMessage);
        java.lang.String formattedMessage = state.mapMessage.getFormattedMessage();
        blackhole.consume(formattedMessage);
    }
}