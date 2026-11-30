package org.apache.logging.log4j.core.filter;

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
public class StringMatchFilterBuild_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"match-text-alpha", "match-text-alpha-beta-gamma-delta"})
        public String text;

        public org.apache.logging.log4j.core.filter.StringMatchFilter.Builder builder;

        @Setup(Level.Iteration)
        public void setup() {
            builder = org.apache.logging.log4j.core.filter.StringMatchFilter.newBuilder();
            builder.setText(text);
            builder.setOnMatch(org.apache.logging.log4j.core.Filter.Result.ACCEPT);
            builder.setOnMismatch(org.apache.logging.log4j.core.Filter.Result.DENY);
        }
    }

    @Benchmark
    public void build(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.filter.StringMatchFilter.Builder builder = state.builder;
        blackhole.consume(builder);
        org.apache.logging.log4j.core.filter.StringMatchFilter result = builder.build();
        blackhole.consume(result);
    }
}