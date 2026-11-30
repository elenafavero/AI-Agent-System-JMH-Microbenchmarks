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
public class MessagePatternConverterNewinstance_WithConfigurationStringarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"plain", "ANSI"})
        public String mode;

        @Param({"1", "3"})
        public int optionCount;

        public org.apache.logging.log4j.core.config.Configuration configuration;
        public String[] options;

        @Setup(Level.Trial)
        public void setup() {
            this.configuration = null;
            this.options = new String[this.optionCount];
            for (int i = 0; i < this.optionCount; i++) {
                this.options[i] = this.mode;
            }
        }
    }

    @Benchmark
    public void benchmarkNewInstance(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.configuration);
        blackhole.consume(state.options);
        for (String option : state.options) {
            blackhole.consume(option);
        }
        org.apache.logging.log4j.core.pattern.MessagePatternConverter result =
                org.apache.logging.log4j.core.pattern.MessagePatternConverter.newInstance(state.configuration, state.options);
        blackhole.consume(result);
    }
}