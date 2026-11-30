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
public class PatternLayoutCreatepatternparser_WithConfiguration {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "16"})
        public int invocationCount;

        public org.apache.logging.log4j.core.config.Configuration configuration;

        @Setup(Level.Iteration)
        public void setup() {
            configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
        }
    }

    @Benchmark
    public void createPatternParser(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        for (int i = 0; i < state.invocationCount; i++) {
            org.apache.logging.log4j.core.pattern.PatternParser parser =
                    org.apache.logging.log4j.core.layout.PatternLayout.createPatternParser(state.configuration);
            blackhole.consume(parser);
        }
        blackhole.consume(state.configuration);
        blackhole.consume(state.invocationCount);
    }
}