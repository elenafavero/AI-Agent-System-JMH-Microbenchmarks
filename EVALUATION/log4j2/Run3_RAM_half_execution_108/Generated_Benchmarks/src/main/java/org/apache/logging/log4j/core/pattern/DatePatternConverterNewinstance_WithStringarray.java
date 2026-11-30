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
public class DatePatternConverterNewinstance_WithStringarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "3", "4"})
        public int optionCount;

        public java.lang.String[] options;

        @Setup(Level.Trial)
        public void setup() {
            if (optionCount == 1) {
                options = new java.lang.String[] {"yyyy-MM-dd HH:mm:ss,SSS"};
            } else if (optionCount == 3) {
                options = new java.lang.String[] {"yyyy-MM-dd'T'HH:mm:ss.SSS", "UTC", "en_US"};
            } else {
                options = new java.lang.String[] {"UNIX_MILLIS", "UTC", "en_US", "extra-token"};
            }
        }
    }

    @Benchmark
    public void benchmarkNewInstance(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String[] localOptions = state.options;
        blackhole.consume(localOptions);
        org.apache.logging.log4j.core.pattern.DatePatternConverter result =
                org.apache.logging.log4j.core.pattern.DatePatternConverter.newInstance(localOptions);
        blackhole.consume(result);
    }
}