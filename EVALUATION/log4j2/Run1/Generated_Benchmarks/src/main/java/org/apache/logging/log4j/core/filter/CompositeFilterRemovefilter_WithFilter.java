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
public class CompositeFilterRemovefilter_WithFilter {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int filterCount;

        @Param({"1", "10"})
        public int removeCount;

        public org.apache.logging.log4j.core.Filter[] baseFilters;
        public org.apache.logging.log4j.core.Filter[] filtersToRemove;
        public org.apache.logging.log4j.core.filter.CompositeFilter compositeFilter;
        public org.apache.logging.log4j.core.filter.CompositeFilter compositeToRemove;
        public org.apache.logging.log4j.core.Filter singleFilterToRemove;

        @Setup(Level.Trial)
        public void setup() {
            int actualRemoveCount = java.lang.Math.min(removeCount, filterCount / 2);
            if (actualRemoveCount < 1) {
                actualRemoveCount = 1;
            }

            baseFilters = new org.apache.logging.log4j.core.Filter[filterCount];
            for (int i = 0; i < filterCount; i++) {
                baseFilters[i] = org.apache.logging.log4j.core.filter.DenyAllFilter.newBuilder().build();
            }

            filtersToRemove = new org.apache.logging.log4j.core.Filter[actualRemoveCount];
            java.lang.System.arraycopy(baseFilters, 0, filtersToRemove, 0, actualRemoveCount);

            compositeFilter = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(baseFilters);
            compositeToRemove = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(filtersToRemove);
            singleFilterToRemove = baseFilters[0];
        }
    }

    @Benchmark
    public void removeSingleFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.Filter filter = state.singleFilterToRemove;
        blackhole.consume(filter);
        org.apache.logging.log4j.core.filter.CompositeFilter result = state.compositeFilter.removeFilter(filter);
        blackhole.consume(result);
    }

    @Benchmark
    public void removeCompositeFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.filter.CompositeFilter filter = state.compositeToRemove;
        blackhole.consume(filter);
        org.apache.logging.log4j.core.filter.CompositeFilter result = state.compositeFilter.removeFilter(filter);
        blackhole.consume(result);
    }
}