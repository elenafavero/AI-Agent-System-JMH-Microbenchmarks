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
public class MapFilterFilter_WithReadonlystringmap {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public org.apache.logging.log4j.core.filter.MapFilter mapFilter;
        public org.apache.logging.log4j.util.ReadOnlyStringMap data;
        public java.lang.String matchValue;
        public java.lang.String missValue;

        @Setup(Level.Trial)
        public void setup() {
            matchValue = new java.lang.String("matchValue");
            missValue = new java.lang.String("missValue");

            java.util.Map<java.lang.String, java.util.List<java.lang.String>> filterMap =
                    new java.util.HashMap<java.lang.String, java.util.List<java.lang.String>>();
            org.apache.logging.log4j.util.SortedArrayStringMap inputData =
                    new org.apache.logging.log4j.util.SortedArrayStringMap(itemCount);

            for (int i = 0; i < itemCount; i++) {
                java.lang.String key = new java.lang.String("key" + i);
                java.util.List<java.lang.String> values = new java.util.ArrayList<java.lang.String>(2);
                values.add(matchValue);
                values.add(new java.lang.String("alternate" + i));
                filterMap.put(key, values);
                inputData.putValue(key, matchValue);
            }

            mapFilter = new org.apache.logging.log4j.core.filter.MapFilter(
                    filterMap,
                    true,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);
            data = inputData;
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.filter.MapFilter mapFilter = state.mapFilter;
        org.apache.logging.log4j.util.ReadOnlyStringMap data = state.data;
        blackhole.consume(mapFilter);
        blackhole.consume(data);
        boolean result = mapFilter.filter(data);
        blackhole.consume(result);
    }
}