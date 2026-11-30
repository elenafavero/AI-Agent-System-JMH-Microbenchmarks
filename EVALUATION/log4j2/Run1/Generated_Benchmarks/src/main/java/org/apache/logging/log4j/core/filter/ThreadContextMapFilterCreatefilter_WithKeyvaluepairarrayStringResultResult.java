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
public class ThreadContextMapFilterCreatefilter_WithKeyvaluepairarrayStringResultResult {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int pairCount;

        @Param({"and", "or"})
        public String operator;

        public org.apache.logging.log4j.core.util.KeyValuePair[] pairs;
        public org.apache.logging.log4j.core.Filter.Result onMatch;
        public org.apache.logging.log4j.core.Filter.Result onMismatch;

        @Setup(Level.Trial)
        public void setup() {
            this.onMatch = org.apache.logging.log4j.core.Filter.Result.ACCEPT;
            this.onMismatch = org.apache.logging.log4j.core.Filter.Result.DENY;
            this.pairs = new org.apache.logging.log4j.core.util.KeyValuePair[this.pairCount];
            for (int i = 0; i < this.pairCount; i++) {
                String key = "key" + (i % 8);
                String value = "value" + i;
                this.pairs[i] = new org.apache.logging.log4j.core.util.KeyValuePair(key, value);
            }
        }
    }

    @Benchmark
    public void createFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.util.KeyValuePair[] localPairs = state.pairs;
        String localOperator = state.operator;
        org.apache.logging.log4j.core.Filter.Result localOnMatch = state.onMatch;
        org.apache.logging.log4j.core.Filter.Result localOnMismatch = state.onMismatch;

        blackhole.consume(localPairs);
        blackhole.consume(localOperator);
        blackhole.consume(localOnMatch);
        blackhole.consume(localOnMismatch);

        org.apache.logging.log4j.core.filter.ThreadContextMapFilter result =
                org.apache.logging.log4j.core.filter.ThreadContextMapFilter.createFilter(
                        localPairs,
                        localOperator,
                        localOnMatch,
                        localOnMismatch);

        blackhole.consume(result);
    }
}