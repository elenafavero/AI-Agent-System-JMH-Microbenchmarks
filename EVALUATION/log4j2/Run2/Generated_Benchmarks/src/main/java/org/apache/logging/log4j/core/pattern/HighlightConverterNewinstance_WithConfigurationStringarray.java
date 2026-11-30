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
public class HighlightConverterNewinstance_WithConfigurationStringarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"%d [%t] %-5level: %msg%n", "%d{ISO8601} [%t] %-5level %logger - %msg%n%throwable"})
        public String pattern;

        @Param({"STYLE=DEFAULT", "STYLE=LOGBACK,disableAnsi=true"})
        public String styleOption;

        public org.apache.logging.log4j.core.config.Configuration configuration;
        public String[] options;

        @Setup(Level.Trial)
        public void setup() {
            this.configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
            this.options = new String[] { pattern, styleOption };
        }
    }

    @Benchmark
    public void benchmarkNewInstance(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        String[] localOptions = state.options.clone();
        blackhole.consume(localOptions);
        org.apache.logging.log4j.core.pattern.HighlightConverter result =
                org.apache.logging.log4j.core.pattern.HighlightConverter.newInstance(state.configuration, localOptions);
        blackhole.consume(result);
    }
}