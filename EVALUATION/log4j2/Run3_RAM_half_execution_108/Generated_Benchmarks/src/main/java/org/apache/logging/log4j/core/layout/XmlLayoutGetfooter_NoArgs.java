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
public class XmlLayoutGetfooter_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"true", "false"})
        public boolean complete;

        @Param({"true", "false"})
        public boolean compact;

        @Param({"UTF-8", "UTF-16"})
        public String charsetName;

        public java.nio.charset.Charset charset;
        public org.apache.logging.log4j.core.layout.XmlLayout layout;

        @Setup
        public void setup() {
            charset = java.nio.charset.Charset.forName(charsetName);
            layout = org.apache.logging.log4j.core.layout.XmlLayout.newBuilder()
                    .setComplete(complete)
                    .setCompact(compact)
                    .setCharset(charset)
                    .build();
        }
    }

    @Benchmark
    public void getFooter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        byte[] footer = state.layout.getFooter();
        blackhole.consume(state.layout);
        blackhole.consume(state.charset);
        blackhole.consume(footer);
        if (footer != null) {
            blackhole.consume(footer.length);
            blackhole.consume(new java.lang.String(footer, state.charset));
        }
    }
}