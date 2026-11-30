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
public class MapLookupLookup_WithLogeventString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "128"})
        public int itemCount;

        public org.apache.logging.log4j.core.lookup.MapLookup lookup;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.String key;

        @Setup(Level.Trial)
        public void setup() {
            java.util.Map<java.lang.String, java.lang.String> backingMap = new java.util.HashMap<java.lang.String, java.lang.String>(itemCount * 2);
            java.util.Map<java.lang.String, java.lang.String> messageMap = new java.util.HashMap<java.lang.String, java.lang.String>(itemCount * 2);
            for (int i = 0; i < itemCount; i++) {
                java.lang.String currentKey = "key-" + i;
                java.lang.String currentValue = "value-" + i;
                java.lang.String messageValue = "event-value-" + i;
                backingMap.put(currentKey, currentValue);
                messageMap.put(currentKey, messageValue);
            }
            key = "key-" + (itemCount / 2);
            lookup = new org.apache.logging.log4j.core.lookup.MapLookup(backingMap);
            event = new org.apache.logging.log4j.core.impl.Log4jLogEvent(
                    "logger-" + itemCount,
                    null,
                    "fqcn-" + itemCount,
                    null,
                    org.apache.logging.log4j.Level.INFO,
                    new org.apache.logging.log4j.message.MapMessage(messageMap),
                    null,
                    null);
        }
    }

    @Benchmark
    public void lookup(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.lookup.MapLookup lookup = state.lookup;
        org.apache.logging.log4j.core.LogEvent event = state.event;
        java.lang.String key = state.key;
        blackhole.consume(lookup);
        blackhole.consume(event);
        blackhole.consume(key);
        java.lang.String result = lookup.lookup(event, key);
        blackhole.consume(result);
    }
}