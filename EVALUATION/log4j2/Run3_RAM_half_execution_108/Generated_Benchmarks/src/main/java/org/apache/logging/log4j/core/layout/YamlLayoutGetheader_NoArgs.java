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
public class YamlLayoutGetheader_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {

        @Param({"true", "false"})
        public boolean complete;

        @Param({"64", "256"})
        public int headerLength;

        @Param({"32", "128"})
        public int footerLength;

        public org.apache.logging.log4j.core.layout.YamlLayout layout;
        public String headerPattern;
        public String footerPattern;
        public byte[] headerBytes;
        public byte[] footerBytes;

        @Setup
        public void setup() {
            StringBuilder headerBuilder = new StringBuilder();
            for (int i = 0; i < headerLength; i++) {
                headerBuilder.append((char) ('a' + (i % 26)));
            }
            headerPattern = headerBuilder.toString();

            StringBuilder footerBuilder = new StringBuilder();
            for (int i = 0; i < footerLength; i++) {
                footerBuilder.append((char) ('A' + (i % 26)));
            }
            footerPattern = footerBuilder.toString();

            headerBytes = headerPattern.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            footerBytes = footerPattern.getBytes(java.nio.charset.StandardCharsets.UTF_8);

            layout = org.apache.logging.log4j.core.layout.YamlLayout.newBuilder()
                    .setCharset(java.nio.charset.StandardCharsets.UTF_8)
                    .setComplete(complete)
                    .setHeader(headerBytes)
                    .setFooter(footerBytes)
                    .build();
        }
    }

    @Benchmark
    public void getHeader(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.layout);
        blackhole.consume(state.headerPattern);
        blackhole.consume(state.footerPattern);
        blackhole.consume(state.headerBytes);
        blackhole.consume(state.footerBytes);
        byte[] result = state.layout.getHeader();
        blackhole.consume(result);
    }
}