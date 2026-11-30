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
public class StyleConverterNewinstance_WithConfigurationStringarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"%m %level %logger", "%d{ISO8601} [%t] %-5p %c - %m%n"})
        public String pattern;

        @Param({"red,bold", "blue,underline"})
        public String styleAttributes;

        @Param({"disableAnsi=true", "noConsoleNoAnsi=true"})
        public String ansiOption;

        public org.apache.logging.log4j.core.config.Configuration configuration;
        public String[] options;

        @Setup(Level.Trial)
        public void setup() {
            configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
            options = new String[] { pattern, styleAttributes, ansiOption };
        }
    }

    @Benchmark
    public void newInstance(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        String[] currentOptions = state.options;
        blackhole.consume(currentOptions);
        org.apache.logging.log4j.core.pattern.StyleConverter result =
                org.apache.logging.log4j.core.pattern.StyleConverter.newInstance(state.configuration, currentOptions);
        blackhole.consume(result);
    }
}