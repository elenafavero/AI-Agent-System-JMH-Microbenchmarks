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
public class CompositeFilterCreatefilters_WithFilterarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int filterCount;

        public org.apache.logging.log4j.core.Filter[] filters;

        @Setup(Level.Trial)
        public void setup() {
            filters = new org.apache.logging.log4j.core.Filter[filterCount];
            for (int i = 0; i < filterCount; i++) {
                filters[i] = new org.apache.logging.log4j.core.filter.AbstractFilter(
                        i % 2 == 0 ? org.apache.logging.log4j.core.Filter.Result.ACCEPT : org.apache.logging.log4j.core.Filter.Result.DENY,
                        i % 2 == 0 ? org.apache.logging.log4j.core.Filter.Result.DENY : org.apache.logging.log4j.core.Filter.Result.NEUTRAL) {
                };
            }
        }
    }

    @Benchmark
    public void createFilters(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.Filter[] input = state.filters;
        blackhole.consume(input);
        for (org.apache.logging.log4j.core.Filter filter : input) {
            blackhole.consume(filter);
        }
        org.apache.logging.log4j.core.filter.CompositeFilter result = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(input);
        blackhole.consume(result);
    }
}