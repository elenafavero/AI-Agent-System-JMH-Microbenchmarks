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
public class MapLookupLookup_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public org.apache.logging.log4j.core.lookup.MapLookup lookup;
        public java.lang.String key;
        public java.util.Map<java.lang.String, java.lang.String> map;

        @Setup(Level.Trial)
        public void setup() {
            map = new java.util.HashMap<java.lang.String, java.lang.String>(itemCount * 2);
            for (int i = 0; i < itemCount; i++) {
                map.put("key-" + i, "value-" + i);
            }
            key = "key-" + (itemCount / 2);
            lookup = new org.apache.logging.log4j.core.lookup.MapLookup(map);
        }
    }

    @Benchmark
    public void lookup(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.lookup);
        blackhole.consume(state.map);
        blackhole.consume(state.key);
        java.lang.String result = state.lookup.lookup(state.key);
        blackhole.consume(result);
    }
}