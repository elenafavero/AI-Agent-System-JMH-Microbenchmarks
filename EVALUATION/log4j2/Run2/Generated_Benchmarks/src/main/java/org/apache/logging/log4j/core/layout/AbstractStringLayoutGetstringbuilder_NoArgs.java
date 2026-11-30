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
public class AbstractStringLayoutGetstringbuilder_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"16", "128"})
        public int iterations;

        public int resetLength;

        @Setup
        public void setup() {
            resetLength = 0;
        }
    }

    @Benchmark
    public void getStringBuilder(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.iterations; i++) {
            java.lang.StringBuilder stringBuilder = AbstractStringLayout.getStringBuilder();
            blackhole.consume(stringBuilder);
            stringBuilder.append(state.iterations);
            blackhole.consume(stringBuilder);
            stringBuilder.setLength(state.resetLength);
            blackhole.consume(stringBuilder);
        }
    }
}