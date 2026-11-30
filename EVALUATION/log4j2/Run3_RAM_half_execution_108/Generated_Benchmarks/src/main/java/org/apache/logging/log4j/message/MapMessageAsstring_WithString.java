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
public class MapMessageAsstring_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int entryCount;

        @Param({"XML", "UNKNOWN"})
        public java.lang.String format;

        public org.apache.logging.log4j.message.MapMessage<?, java.lang.String> mapMessage;
        public java.lang.String valuePrefix;

        @Setup(Level.Trial)
        public void setup() {
            valuePrefix = new java.lang.String("value-");
            mapMessage = new org.apache.logging.log4j.message.MapMessage<>();
            for (int i = 0; i < entryCount; i++) {
                java.lang.String key = new java.lang.StringBuilder().append("key-").append(i).toString();
                java.lang.String value = new java.lang.StringBuilder().append(valuePrefix).append(i).toString();
                mapMessage.put(key, value);
            }
        }
    }

    @Benchmark
    public void asString(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.message.MapMessage<?, java.lang.String> message = state.mapMessage;
        java.lang.String format = state.format;
        blackhole.consume(message);
        blackhole.consume(format);
        java.lang.String result = message.asString(format);
        blackhole.consume(result);
    }
}