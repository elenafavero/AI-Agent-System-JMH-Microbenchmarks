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
public class MapMessageNewinstance_WithMap {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100"})
        public int itemCount;

        public org.apache.logging.log4j.message.MapMessage<?, java.lang.String> mapMessage;
        public java.util.Map<java.lang.String, java.lang.String> inputMap;
        public int valueSeed;

        @Setup(Level.Trial)
        public void setup() {
            valueSeed = 7;
            inputMap = new java.util.LinkedHashMap<java.lang.String, java.lang.String>();
            for (int i = 0; i < itemCount; i++) {
                inputMap.put("key" + i, "value" + (valueSeed + i));
            }
            mapMessage = new org.apache.logging.log4j.message.MapMessage<>();
        }
    }

    @Benchmark
    public void newInstance(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.Map<java.lang.String, java.lang.String> map = state.inputMap;
        blackhole.consume(map);
        org.apache.logging.log4j.message.MapMessage<?, java.lang.String> result = state.mapMessage.newInstance(map);
        blackhole.consume(result);
    }
}