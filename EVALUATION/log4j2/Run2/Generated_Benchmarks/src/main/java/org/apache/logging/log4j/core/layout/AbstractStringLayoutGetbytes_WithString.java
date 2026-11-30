package org.apache.logging.log4j.core.layout;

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
public class AbstractStringLayoutGetbytes_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"64", "1024"})
        public int size;

        @Param({"UTF-8", "ISO-8859-1"})
        public String charsetName;

        public TestLayout layout;
        public String input;

        @Setup(Level.Trial)
        public void setup() {
            this.layout = new TestLayout(java.nio.charset.Charset.forName(charsetName));
            final StringBuilder builder = new StringBuilder(size);
            final String seed = "Log4jBenchmarkPayload123ÄÖÜßé漢字";
            while (builder.length() < size) {
                builder.append(seed);
            }
            this.input = builder.substring(0, size);
        }
    }

    @Benchmark
    public void getBytes(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.input);
        blackhole.consume(state.layout);
        byte[] result = state.layout.getBytes(state.input);
        blackhole.consume(result);
    }

    static final class TestLayout extends AbstractStringLayout {
        TestLayout(java.nio.charset.Charset charset) {
            super(charset);
        }

        @Override
        public String toSerializable(org.apache.logging.log4j.core.LogEvent event) {
            return event.getMessage().getFormattedMessage();
        }
    }
}