package org.apache.logging.log4j.core.pattern;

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
public class EncodingPatternConverterNewinstance_WithConfigurationStringarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"%m", "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"})
        public String pattern;

        @Param({"HTML", "JSON"})
        public String escapeFormat;

        public org.apache.logging.log4j.core.config.Configuration configuration;
        public String[] options;

        @Setup(Level.Trial)
        public void setUp() {
            configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
        }

        @Setup(Level.Invocation)
        public void setUpInvocation() {
            options = new String[] { pattern, escapeFormat };
        }
    }

    @Benchmark
    public void benchmarkNewInstance(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.configuration);
        blackhole.consume(state.options);
        blackhole.consume(state.pattern);
        blackhole.consume(state.escapeFormat);
        blackhole.consume(EncodingPatternConverter.newInstance(state.configuration, state.options));
    }
}