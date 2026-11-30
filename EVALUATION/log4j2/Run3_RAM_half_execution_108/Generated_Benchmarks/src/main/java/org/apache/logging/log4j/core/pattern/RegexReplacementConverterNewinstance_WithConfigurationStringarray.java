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
public class RegexReplacementConverterNewinstance_WithConfigurationStringarray {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"%msg %logger %level", "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"})
        public String pattern;

        @Param({"\\s+", "[A-Za-z0-9_]+"})
        public String regex;

        @Param({"_", "REPLACED"})
        public String substitution;

        public org.apache.logging.log4j.core.config.Configuration configuration;
        public String[] options;

        @Setup(Level.Trial)
        public void setup() {
            configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            options = new String[] {pattern, regex, substitution};
        }
    }

    @Benchmark
    public void benchmarkNewInstance(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.configuration);
        blackhole.consume(state.options);
        blackhole.consume(state.options[0]);
        blackhole.consume(state.options[1]);
        blackhole.consume(state.options[2]);
        org.apache.logging.log4j.core.pattern.RegexReplacementConverter result =
                org.apache.logging.log4j.core.pattern.RegexReplacementConverter.newInstance(
                        state.configuration, state.options);
        blackhole.consume(result);
    }
}