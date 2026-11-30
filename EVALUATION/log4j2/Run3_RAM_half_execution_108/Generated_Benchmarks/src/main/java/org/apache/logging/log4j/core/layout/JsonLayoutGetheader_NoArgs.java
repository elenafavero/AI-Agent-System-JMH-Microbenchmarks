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
public class JsonLayoutGetheader_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"UTF-8", "UTF-16"})
        public String charsetName;

        @Param({"true", "false"})
        public boolean compact;

        @Param({"true", "false"})
        public boolean eventEol;

        public boolean complete = true;
        public org.apache.logging.log4j.core.layout.JsonLayout layout;

        @Setup
        public void setup() {
            org.apache.logging.log4j.core.layout.JsonLayout.Builder builder = org.apache.logging.log4j.core.layout.JsonLayout.newBuilder();
            builder.setConfiguration(new org.apache.logging.log4j.core.config.DefaultConfiguration());
            builder.setCharset(java.nio.charset.Charset.forName(charsetName));
            builder.setComplete(complete);
            builder.setCompact(compact);
            builder.setEventEol(eventEol);
            layout = builder.build();
        }
    }

    @Benchmark
    public void getHeader(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        byte[] header = state.layout.getHeader();
        blackhole.consume(header);
        blackhole.consume(header.length);
    }
}