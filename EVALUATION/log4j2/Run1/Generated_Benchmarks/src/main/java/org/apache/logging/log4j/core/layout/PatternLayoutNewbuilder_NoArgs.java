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

@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class PatternLayoutNewbuilder_NoArgs {

    @Param({"10", "100"})
    public int operations;

    public java.util.List<PatternLayout.Builder> builders;

    @Setup
    public void setup() {
        builders = new java.util.ArrayList<PatternLayout.Builder>(operations);
        for (int i = 0; i < operations; i++) {
            builders.add(PatternLayout.newBuilder());
        }
    }

    @Benchmark
    public void newBuilder(org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < operations; i++) {
            PatternLayout.Builder builder = PatternLayout.newBuilder();
            blackhole.consume(builder);
        }
        blackhole.consume(builders);
    }
}