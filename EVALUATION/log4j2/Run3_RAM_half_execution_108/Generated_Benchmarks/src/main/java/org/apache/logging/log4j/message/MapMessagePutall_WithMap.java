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
public class MapMessagePutall_WithMap {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int itemCount;

        public java.util.Map<String, String> sourceMap;
        public StringMapMessage message;

        @Setup(Level.Trial)
        public void setUp() {
            sourceMap = new java.util.LinkedHashMap<String, String>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                sourceMap.put("key-" + i, "value-" + i);
            }
        }

        @Setup(Level.Invocation)
        public void setUpInvocation() {
            message = new StringMapMessage();
        }
    }

    @Benchmark
    public void putAll(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.sourceMap);
        blackhole.consume(state.message);
        state.message.putAll(state.sourceMap);
        blackhole.consume(state.message);
        blackhole.consume(state.message.getData());
        blackhole.consume(state.message.getFormattedMessage());
    }
}