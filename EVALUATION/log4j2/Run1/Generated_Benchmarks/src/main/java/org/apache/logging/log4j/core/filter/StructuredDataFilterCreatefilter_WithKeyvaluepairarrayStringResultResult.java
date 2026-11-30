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
@State(Scope.Thread)
public class StructuredDataFilterCreatefilter_WithKeyvaluepairarrayStringResultResult {

    @Param({"4", "16"})
    public int pairCount;

    public String oper;
    public org.apache.logging.log4j.core.Filter.Result match;
    public org.apache.logging.log4j.core.Filter.Result mismatch;
    public org.apache.logging.log4j.core.util.KeyValuePair[] pairs;

    @Setup(Level.Trial)
    public void setup() {
        oper = (pairCount & 1) == 0 ? "and" : "or";
        match = org.apache.logging.log4j.core.Filter.Result.ACCEPT;
        mismatch = org.apache.logging.log4j.core.Filter.Result.DENY;
        pairs = new org.apache.logging.log4j.core.util.KeyValuePair[pairCount];
        for (int i = 0; i < pairCount; i++) {
            String key = "key" + (i % 4);
            String value = "value" + i;
            pairs[i] = new org.apache.logging.log4j.core.util.KeyValuePair(key, value);
        }
    }

    @Benchmark
    public void createFilter(org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.filter.StructuredDataFilter filter =
                org.apache.logging.log4j.core.filter.StructuredDataFilter.createFilter(pairs, oper, match, mismatch);
        blackhole.consume(pairs);
        blackhole.consume(oper);
        blackhole.consume(match);
        blackhole.consume(mismatch);
        blackhole.consume(filter);
    }
}