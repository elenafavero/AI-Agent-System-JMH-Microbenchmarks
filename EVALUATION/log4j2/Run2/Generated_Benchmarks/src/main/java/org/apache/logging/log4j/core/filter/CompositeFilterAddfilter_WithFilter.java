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
        public int baseFilterCount;

        @Param({"1", "10"})
        public int addFilterCount;

        public org.apache.logging.log4j.core.filter.CompositeFilter baseComposite;
        public org.apache.logging.log4j.core.Filter singleFilter;
        public org.apache.logging.log4j.core.filter.CompositeFilter compositeToAdd;

        @Setup(Level.Trial)
        public void setup() {
            org.apache.logging.log4j.core.Filter[] baseFilters = new org.apache.logging.log4j.core.Filter[baseFilterCount];
            for (int i = 0; i < baseFilterCount; i++) {
                baseFilters[i] = org.apache.logging.log4j.core.filter.DenyAllFilter.newBuilder().build();
            }
            baseComposite = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(baseFilters);
            singleFilter = org.apache.logging.log4j.core.filter.DenyAllFilter.newBuilder().build();

            org.apache.logging.log4j.core.Filter[] addedFilters = new org.apache.logging.log4j.core.Filter[addFilterCount];
            for (int i = 0; i < addFilterCount; i++) {
                addedFilters[i] = org.apache.logging.log4j.core.filter.DenyAllFilter.newBuilder().build();
            }
            compositeToAdd = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(addedFilters);
        }
    }

    @Benchmark
    public void addSingleFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.Filter filter = state.singleFilter;
        blackhole.consume(filter);
        org.apache.logging.log4j.core.filter.CompositeFilter result = state.baseComposite.addFilter(filter);
        blackhole.consume(result);
    }

    @Benchmark
    public void addCompositeFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.Filter filter = state.compositeToAdd;
        blackhole.consume(filter);
        org.apache.logging.log4j.core.filter.CompositeFilter result = state.baseComposite.addFilter(filter);
        blackhole.consume(result);
    }
}