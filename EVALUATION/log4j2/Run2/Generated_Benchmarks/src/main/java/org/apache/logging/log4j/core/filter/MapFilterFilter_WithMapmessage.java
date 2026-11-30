package org.apache.logging.log4j.core.filter;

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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MapFilterFilter_WithMapmessage {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        @Param({"true", "false"})
        public boolean useAnd;

        public org.apache.logging.log4j.core.filter.MapFilter mapFilter;
        public org.apache.logging.log4j.message.StringMapMessage mapMessage;

        @Setup
        public void setup() {
            java.util.Map<java.lang.String, java.util.List<java.lang.String>> filterMap =
                    new java.util.HashMap<java.lang.String, java.util.List<java.lang.String>>();
            mapMessage = new org.apache.logging.log4j.message.StringMapMessage();

            for (int i = 0; i < itemCount; i++) {
                java.lang.String key = "key" + i;
                java.util.List<java.lang.String> values = new java.util.ArrayList<java.lang.String>();
                java.lang.String matchingValue = "value" + i;
                values.add(matchingValue);
                values.add("alt" + i);
                filterMap.put(key, values);
                mapMessage.put(key, matchingValue);
            }

            org.apache.logging.log4j.core.util.KeyValuePair[] pairs =
                    new org.apache.logging.log4j.core.util.KeyValuePair[filterMap.size()];
            int index = 0;
            for (java.util.Map.Entry<java.lang.String, java.util.List<java.lang.String>> entry : filterMap.entrySet()) {
                java.lang.String joinedValues = java.lang.String.join(",", entry.getValue());
                pairs[index++] = new org.apache.logging.log4j.core.util.KeyValuePair(entry.getKey(), joinedValues);
            }

            mapFilter = org.apache.logging.log4j.core.filter.MapFilter.createFilter(
                    pairs,
                    useAnd ? "and" : "or",
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.mapFilter.filter(state.mapMessage);
        blackhole.consume(state.mapMessage);
        blackhole.consume(state.mapFilter);
        blackhole.consume(result);
    }
}