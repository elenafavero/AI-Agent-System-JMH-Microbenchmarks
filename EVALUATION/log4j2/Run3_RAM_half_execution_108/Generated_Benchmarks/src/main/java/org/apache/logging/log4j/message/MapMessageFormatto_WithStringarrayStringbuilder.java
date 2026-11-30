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
public class MapMessageFormatto_WithStringarrayStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int entryCount;

        @Param({"JSON", "XML"})
        public String formatName;

        public org.apache.logging.log4j.message.MapMessage<?, String> message;
        public String[] formats;
        public StringBuilder buffer;
        public String valuePrefix;

        @Setup(Level.Trial)
        public void setup() {
            valuePrefix = "value-prefix";
            message = new org.apache.logging.log4j.message.MapMessage<>();
            for (int i = 0; i < entryCount; i++) {
                message.put("key" + i, valuePrefix + i);
            }
            formats = new String[] { formatName };
            buffer = new StringBuilder(entryCount * 32);
        }

        @Setup(Level.Invocation)
        public void resetBuffer() {
            buffer.setLength(0);
        }
    }

    @Benchmark
    public void formatTo(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.message);
        blackhole.consume(state.formats);
        blackhole.consume(state.buffer);
        state.message.formatTo(state.formats, state.buffer);
        blackhole.consume(state.buffer);
        blackhole.consume(state.buffer.length());
        blackhole.consume(state.buffer.toString());
    }
}