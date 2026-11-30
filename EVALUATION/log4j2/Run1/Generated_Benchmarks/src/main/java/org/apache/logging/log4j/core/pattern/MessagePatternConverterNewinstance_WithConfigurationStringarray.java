package org.apache.logging.log4j.core.pattern;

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
public class MessagePatternConverterNewinstance_WithConfigurationStringarray {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"1", "3", "5"})
        public int optionCount;

        public org.apache.logging.log4j.core.config.Configuration configuration;
        public String[] options;
        public String ansiToken;
        public String htmlToken;
        public String noLookupsToken;
        public String customTokenPrefix;

        @Setup
        public void setup() {
            this.configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
            this.ansiToken = new String("ANSI");
            this.htmlToken = new String("HTML");
            this.noLookupsToken = new String("nolookups");
            this.customTokenPrefix = new String("format");
            this.options = new String[this.optionCount];
            this.options[0] = this.ansiToken;
            for (int i = 1; i < this.optionCount; i++) {
                if (i % 2 == 0) {
                    this.options[i] = this.noLookupsToken + i;
                } else if (i % 3 == 0) {
                    this.options[i] = this.htmlToken + i;
                } else {
                    this.options[i] = this.customTokenPrefix + i;
                }
            }
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.config.Configuration configuration = state.configuration;
        String[] options = state.options;
        blackhole.consume(configuration);
        blackhole.consume(options);
        for (String option : options) {
            blackhole.consume(option);
        }
        org.apache.logging.log4j.core.pattern.MessagePatternConverter result =
                org.apache.logging.log4j.core.pattern.MessagePatternConverter.newInstance(configuration, options);
        blackhole.consume(result);
    }
}