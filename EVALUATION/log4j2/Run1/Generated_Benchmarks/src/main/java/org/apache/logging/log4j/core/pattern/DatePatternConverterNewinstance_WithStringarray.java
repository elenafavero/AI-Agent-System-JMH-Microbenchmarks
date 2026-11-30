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
public class DatePatternConverterNewinstance_WithStringarray {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"ISO8601", "ABSOLUTE", "yyyy-MM-dd HH:mm:ss,SSS", "yyyy-MM-dd HH:mm:ss,SSS,UTC"})
        public String optionSpec;

        public String[] options;

        @Setup
        public void setup() {
            options = optionSpec.split(",");
        }
    }

    @Benchmark
    public void benchmarkNewInstance(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        String[] options = state.options.clone();
        blackhole.consume(options);
        org.apache.logging.log4j.core.pattern.DatePatternConverter converter =
                org.apache.logging.log4j.core.pattern.DatePatternConverter.newInstance(options);
        blackhole.consume(converter);
    }
}