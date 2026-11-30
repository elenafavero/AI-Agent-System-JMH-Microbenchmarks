package org.apache.logging.log4j.core.config;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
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
public class LoggerConfigNewbuilder_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        public int invocationCount;
        public java.lang.String seed;

        @Setup
        public void setup() {
            this.invocationCount = 128;
            this.seed = "logger-config-builder";
        }
    }

    @Benchmark
    public void newBuilder(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.invocationCount; i++) {
            blackhole.consume(state.seed);
            org.apache.logging.log4j.core.config.LoggerConfig.Builder<?> builder =
                    org.apache.logging.log4j.core.config.LoggerConfig.newBuilder();
            blackhole.consume(builder);
        }
    }
}