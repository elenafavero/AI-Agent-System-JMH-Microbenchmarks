package org.apache.logging.log4j.core.layout;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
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
public class AbstractStringLayoutGetbytes_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"US-ASCII", "UTF-8", "UTF-16"})
        public String charsetName;

        @Param({"32", "256", "2048"})
        public int size;

        public String input;
        public LayoutUnderTest layout;

        @Setup
        public void setup() {
            layout = new LayoutUnderTest(java.nio.charset.Charset.forName(charsetName));
            java.lang.StringBuilder builder = new java.lang.StringBuilder(size * 2);
            int seed = size;
            while (builder.length() < size) {
                seed = seed * 1664525 + 1013904223;
                builder.append("Log4jBenchmark-");
                builder.append(java.lang.Integer.toHexString(seed));
                builder.append('-');
            }
            input = builder.substring(0, size);
        }
    }

    @Benchmark
    public void getBytes(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        String value = state.input;
        blackhole.consume(value);
        LayoutUnderTest layout = state.layout;
        blackhole.consume(layout);
        byte[] result = layout.getBytes(value);
        blackhole.consume(result);
    }

    static final class LayoutUnderTest extends org.apache.logging.log4j.core.layout.AbstractStringLayout {
        LayoutUnderTest(java.nio.charset.Charset charset) {
            super(charset);
        }

        @Override
        public String toSerializable(org.apache.logging.log4j.core.LogEvent event) {
            return event.getMessage().getFormattedMessage();
        }
    }
}