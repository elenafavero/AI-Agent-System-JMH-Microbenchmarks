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
public class XmlLayoutGetheader_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"UTF-8", "UTF-16"})
        public String charsetName;

        @Param({"true", "false"})
        public boolean compact;

        @Param({"true"})
        public boolean complete;

        public org.apache.logging.log4j.core.layout.XmlLayout xmlLayout;

        @Setup(Level.Trial)
        public void setup() {
            this.xmlLayout = org.apache.logging.log4j.core.layout.XmlLayout.newBuilder()
                    .setCharset(java.nio.charset.Charset.forName(charsetName))
                    .setCompact(compact)
                    .setComplete(complete)
                    .build();
        }
    }

    @Benchmark
    public void getHeader(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.layout.XmlLayout layout = state.xmlLayout;
        blackhole.consume(layout);
        byte[] header = layout.getHeader();
        blackhole.consume(header);
    }
}