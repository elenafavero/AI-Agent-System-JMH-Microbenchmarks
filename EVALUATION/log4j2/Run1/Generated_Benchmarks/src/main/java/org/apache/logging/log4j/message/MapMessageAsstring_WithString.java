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
        public int itemCount;

        @Param({"XML", "JSON"})
        public String format;

        public org.apache.logging.log4j.message.MapMessage message;
        public java.util.Map<String, String> sourceData;
        public String keyPrefix;
        public String valuePrefix;

        @Setup(Level.Trial)
        public void setup() {
            keyPrefix = new String("key");
            valuePrefix = new String("value");
            sourceData = new java.util.LinkedHashMap<String, String>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                String key = keyPrefix + i;
                String value = valuePrefix + i;
                sourceData.put(key, value);
            }
            message = new org.apache.logging.log4j.message.MapMessage(new java.util.LinkedHashMap<String, String>(sourceData));
        }
    }

    @Benchmark
    public void asString(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.sourceData);
        blackhole.consume(state.keyPrefix);
        blackhole.consume(state.valuePrefix);
        blackhole.consume(state.message);
        blackhole.consume(state.format);
        String result = state.message.asString(state.format);
        blackhole.consume(result);
    }
}