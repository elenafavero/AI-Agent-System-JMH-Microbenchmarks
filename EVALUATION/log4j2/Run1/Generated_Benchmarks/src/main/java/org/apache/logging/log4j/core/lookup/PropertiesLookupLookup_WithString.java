package org.apache.logging.log4j.core.lookup;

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
public class PropertiesLookupLookup_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "256"})
        public int propertyCount;

        public org.apache.logging.log4j.core.lookup.PropertiesLookup lookup;
        public String existingKey;
        public String fallbackKey;

        @Setup(Level.Trial)
        public void setup() {
            java.util.Map<String, String> properties = new java.util.HashMap<String, String>();
            for (int i = 0; i < propertyCount; i++) {
                properties.put("key-" + i, "value-" + i);
            }
            existingKey = "key-" + (propertyCount / 2);
            fallbackKey = "missing-" + propertyCount;
            properties.put("fallback", "fallback-" + propertyCount);
            lookup = new org.apache.logging.log4j.core.lookup.PropertiesLookup(properties);
        }
    }

    @Benchmark
    public void lookup(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        String key = state.existingKey;
        blackhole.consume(key);
        String result = state.lookup.lookup(key);
        blackhole.consume(result);
    }
}