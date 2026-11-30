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
        @Param({"16", "256"})
        public int itemCount;

        public org.apache.logging.log4j.core.lookup.MapLookup lookup;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.String key;
        public java.util.Map<java.lang.String, java.lang.String> backingMap;
        public org.apache.logging.log4j.message.StringMapMessage message;
        public java.lang.String loggerName;

        @Setup(Level.Trial)
        public void setup() {
            this.backingMap = new java.util.HashMap<java.lang.String, java.lang.String>(itemCount * 2);
            this.message = new org.apache.logging.log4j.message.StringMapMessage(itemCount);
            for (int i = 0; i < itemCount; i++) {
                java.lang.String currentKey = "key-" + i;
                java.lang.String currentValue = "value-" + i + "-payload";
                this.backingMap.put(currentKey, currentValue + "-map");
                this.message.with(currentKey, currentValue + "-event");
            }
            this.key = "key-" + (itemCount / 2);
            this.lookup = new org.apache.logging.log4j.core.lookup.MapLookup(this.backingMap);
            this.loggerName = "benchmark.logger." + itemCount;
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(this.message)
                    .build();
        }
    }

    @Benchmark
    public void lookup(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.lookup);
        blackhole.consume(state.event);
        blackhole.consume(state.key);
        java.lang.String result = state.lookup.lookup(state.event, state.key);
        blackhole.consume(result);
    }
}