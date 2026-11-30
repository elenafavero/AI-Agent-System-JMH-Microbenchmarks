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
public class ThreadContextMapFilterCreatefilter_WithKeyvaluepairarrayStringResultResult {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"4", "16"})
        public int pairCount;

        @Param({"and", "or"})
        public String oper;

        public org.apache.logging.log4j.core.util.KeyValuePair[] pairs;
        public org.apache.logging.log4j.core.Filter.Result match;
        public org.apache.logging.log4j.core.Filter.Result mismatch;

        @Setup
        public void setup() {
            this.match = org.apache.logging.log4j.core.Filter.Result.ACCEPT;
            this.mismatch = org.apache.logging.log4j.core.Filter.Result.DENY;
            this.pairs = new org.apache.logging.log4j.core.util.KeyValuePair[pairCount];
            for (int i = 0; i < pairCount; i++) {
                this.pairs[i] = new org.apache.logging.log4j.core.util.KeyValuePair(
                        "key" + (i % 4),
                        "value" + i);
            }
        }
    }

    @Benchmark
    public void createFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.util.KeyValuePair[] localPairs = state.pairs;
        String localOper = state.oper;
        org.apache.logging.log4j.core.Filter.Result localMatch = state.match;
        org.apache.logging.log4j.core.Filter.Result localMismatch = state.mismatch;

        blackhole.consume(localPairs);
        blackhole.consume(localOper);
        blackhole.consume(localMatch);
        blackhole.consume(localMismatch);

        ThreadContextMapFilter result =
                ThreadContextMapFilter.createFilter(localPairs, localOper, localMatch, localMismatch);
        blackhole.consume(result);
    }
}