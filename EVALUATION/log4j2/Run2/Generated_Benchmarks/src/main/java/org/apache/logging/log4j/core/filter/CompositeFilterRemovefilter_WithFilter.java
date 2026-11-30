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

        public int removeIndex;
        public org.apache.logging.log4j.core.Filter[] filters;
        public org.apache.logging.log4j.core.filter.CompositeFilter compositeFilter;
        public org.apache.logging.log4j.core.filter.CompositeFilter nestedCompositeFilter;
        public org.apache.logging.log4j.core.Filter singleFilterToRemove;

        @Setup(Level.Trial)
        public void setup() {
            removeIndex = 1;
            filters = new org.apache.logging.log4j.core.Filter[filterCount];
            for (int i = 0; i < filterCount; i++) {
                filters[i] = new LocalFilter(i);
            }
            if (removeIndex >= filterCount) {
                removeIndex = filterCount - 1;
            }
            compositeFilter = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(filters);
            singleFilterToRemove = filters[removeIndex];

            int nestedSize = filterCount / 2;
            if (nestedSize < 1) {
                nestedSize = 1;
            }
            org.apache.logging.log4j.core.Filter[] nestedFilters = new org.apache.logging.log4j.core.Filter[nestedSize];
            for (int i = 0; i < nestedSize; i++) {
                nestedFilters[i] = filters[i];
            }
            nestedCompositeFilter = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(nestedFilters);
        }
    }

    @Benchmark
    public void removeSingleFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.filter.CompositeFilter composite = state.compositeFilter;
        org.apache.logging.log4j.core.Filter filter = state.singleFilterToRemove;
        blackhole.consume(composite);
        blackhole.consume(filter);
        org.apache.logging.log4j.core.filter.CompositeFilter result = composite.removeFilter(filter);
        blackhole.consume(result);
    }

    @Benchmark
    public void removeCompositeFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.filter.CompositeFilter composite = state.compositeFilter;
        org.apache.logging.log4j.core.filter.CompositeFilter filter = state.nestedCompositeFilter;
        blackhole.consume(composite);
        blackhole.consume(filter);
        org.apache.logging.log4j.core.filter.CompositeFilter result = composite.removeFilter(filter);
        blackhole.consume(result);
    }

    public static final class LocalFilter extends org.apache.logging.log4j.core.filter.AbstractFilter {
        private final int id;

        public LocalFilter(int id) {
            this.id = id;
        }

        @Override
        public org.apache.logging.log4j.core.Filter.Result filter(org.apache.logging.log4j.core.LogEvent event) {
            return (id & 1) == 0
                    ? org.apache.logging.log4j.core.Filter.Result.NEUTRAL
                    : org.apache.logging.log4j.core.Filter.Result.DENY;
        }
    }
}