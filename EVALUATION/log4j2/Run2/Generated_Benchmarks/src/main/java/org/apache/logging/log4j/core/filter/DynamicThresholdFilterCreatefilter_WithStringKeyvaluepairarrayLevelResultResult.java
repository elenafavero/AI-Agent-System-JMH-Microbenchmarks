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
public class DynamicThresholdFilterCreatefilter_WithStringKeyvaluepairarrayLevelResultResult {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"4", "16"})
        public int pairCount;

        public String key;
        public org.apache.logging.log4j.Level defaultThreshold;
        public org.apache.logging.log4j.core.Filter.Result onMatch;
        public org.apache.logging.log4j.core.Filter.Result onMismatch;
        public org.apache.logging.log4j.core.util.KeyValuePair[] pairs;

        @Setup(Level.Trial)
        public void setup() {
            key = "userRole";
            defaultThreshold = org.apache.logging.log4j.Level.INFO;
            onMatch = org.apache.logging.log4j.core.Filter.Result.ACCEPT;
            onMismatch = org.apache.logging.log4j.core.Filter.Result.DENY;
            pairs = new org.apache.logging.log4j.core.util.KeyValuePair[pairCount];
            for (int i = 0; i < pairCount; i++) {
                String pairKey = "role" + i;
                String pairValue;
                switch (i % 6) {
                    case 0:
                        pairValue = org.apache.logging.log4j.Level.DEBUG.name();
                        break;
                    case 1:
                        pairValue = org.apache.logging.log4j.Level.INFO.name();
                        break;
                    case 2:
                        pairValue = org.apache.logging.log4j.Level.WARN.name();
                        break;
                    case 3:
                        pairValue = org.apache.logging.log4j.Level.ERROR.name();
                        break;
                    case 4:
                        pairValue = org.apache.logging.log4j.Level.TRACE.name();
                        break;
                    default:
                        pairValue = org.apache.logging.log4j.Level.FATAL.name();
                        break;
                }
                pairs[i] = new org.apache.logging.log4j.core.util.KeyValuePair(pairKey, pairValue);
            }
        }
    }

    @Benchmark
    public void createFilter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.key);
        blackhole.consume(state.defaultThreshold);
        blackhole.consume(state.onMatch);
        blackhole.consume(state.onMismatch);
        for (org.apache.logging.log4j.core.util.KeyValuePair pair : state.pairs) {
            blackhole.consume(pair);
            blackhole.consume(pair.getKey());
            blackhole.consume(pair.getValue());
        }
        DynamicThresholdFilter result = DynamicThresholdFilter.createFilter(
                state.key,
                state.pairs,
                state.defaultThreshold,
                state.onMatch,
                state.onMismatch);
        blackhole.consume(result);
    }
}