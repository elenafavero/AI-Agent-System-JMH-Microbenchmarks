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
public class CompositeFilterAddfilter_WithFilter {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int filterCount;

        public org.apache.logging.log4j.core.Filter[] baseFilters;
        public org.apache.logging.log4j.core.Filter[] nestedFilters;
        public org.apache.logging.log4j.core.filter.CompositeFilter baseComposite;
        public org.apache.logging.log4j.core.Filter singleFilter;
        public org.apache.logging.log4j.core.filter.CompositeFilter nestedComposite;
        public String[] names;

        @Setup(Level.Trial)
        public void setup() {
            names = new String[filterCount];
            baseFilters = new org.apache.logging.log4j.core.Filter[filterCount];
            nestedFilters = new org.apache.logging.log4j.core.Filter[filterCount];
            for (int i = 0; i < filterCount; i++) {
                names[i] = "LEVEL_" + i;
                baseFilters[i] = org.apache.logging.log4j.core.filter.LevelMatchFilter.newBuilder()
                        .setLevel(org.apache.logging.log4j.Level.INFO)
                        .setOnMatch(org.apache.logging.log4j.core.Filter.Result.ACCEPT)
                        .setOnMismatch(org.apache.logging.log4j.core.Filter.Result.DENY)
                        .build();
                nestedFilters[i] = org.apache.logging.log4j.core.filter.LevelMatchFilter.newBuilder()
                        .setLevel(org.apache.logging.log4j.Level.DEBUG)
                        .setOnMatch(org.apache.logging.log4j.core.Filter.Result.NEUTRAL)
                        .setOnMismatch(org.apache.logging.log4j.core.Filter.Result.DENY)
                        .build();
            }
            baseComposite = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(baseFilters);
            nestedComposite = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(nestedFilters);
            singleFilter = org.apache.logging.log4j.core.filter.LevelMatchFilter.newBuilder()
                    .setLevel(org.apache.logging.log4j.Level.WARN)
                    .setOnMatch(org.apache.logging.log4j.core.Filter.Result.ACCEPT)
                    .setOnMismatch(org.apache.logging.log4j.core.Filter.Result.DENY)
                    .build();
        }
    }

    @Benchmark
    public void addSingleFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.Filter filter = state.singleFilter;
        org.apache.logging.log4j.core.filter.CompositeFilter composite = state.baseComposite;
        blackhole.consume(filter);
        blackhole.consume(composite);
        org.apache.logging.log4j.core.filter.CompositeFilter result = composite.addFilter(filter);
        blackhole.consume(result);
    }

    @Benchmark
    public void addCompositeFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.filter.CompositeFilter filter = state.nestedComposite;
        org.apache.logging.log4j.core.filter.CompositeFilter composite = state.baseComposite;
        blackhole.consume(filter);
        blackhole.consume(composite);
        org.apache.logging.log4j.core.filter.CompositeFilter result = composite.addFilter(filter);
        blackhole.consume(result);
    }
}