package org.apache.logging.log4j.core.layout;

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
public class PatternLayoutNewbuilder_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int repetitions;

        public java.util.List<org.apache.logging.log4j.core.layout.PatternLayout.Builder> builders;

        @Setup(Level.Iteration)
        public void setup() {
            builders = new java.util.ArrayList<org.apache.logging.log4j.core.layout.PatternLayout.Builder>(repetitions);
            for (int i = 0; i < repetitions; i++) {
                builders.add(org.apache.logging.log4j.core.layout.PatternLayout.newBuilder());
            }
        }
    }

    @Benchmark
    public void newBuilder(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        for (int i = 0; i < state.repetitions; i++) {
            org.apache.logging.log4j.core.layout.PatternLayout.Builder builder =
                    org.apache.logging.log4j.core.layout.PatternLayout.newBuilder();
            blackhole.consume(builder);
            blackhole.consume(state.builders.get(i));
        }
    }
}