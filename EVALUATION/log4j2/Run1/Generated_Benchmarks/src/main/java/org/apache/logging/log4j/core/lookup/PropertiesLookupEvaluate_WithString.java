package org.apache.logging.log4j.core.lookup;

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
public class PropertiesLookupEvaluate_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "256"})
        public int itemCount;

        @Param({"configHit", "contextHit"})
        public String keyKind;

        public PropertiesLookup lookup;
        public String key;

        @Setup(Level.Trial)
        public void setup() {
            java.util.Map<String, String> contextProperties = new java.util.HashMap<String, String>();
            org.apache.logging.log4j.core.config.Property[] configProperties =
                    new org.apache.logging.log4j.core.config.Property[itemCount];

            for (int i = 0; i < itemCount; i++) {
                String currentKey = "key-" + i;
                String currentValue = "value-" + i;
                contextProperties.put(currentKey, currentValue);
                configProperties[i] = org.apache.logging.log4j.core.config.Property.createProperty(currentKey, currentValue);
            }

            lookup = new PropertiesLookup(configProperties, contextProperties);
            key = "configHit".equals(keyKind) ? "key-" + (itemCount / 2) : "key-" + (itemCount - 1);
        }
    }

    @Benchmark
    public void evaluate(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.lookup);
        blackhole.consume(state.key);
        LookupResult result = state.lookup.evaluate(state.key);
        blackhole.consume(result);
        if (result != null) {
            blackhole.consume(result.value());
            blackhole.consume(result.isLookupEvaluationAllowedInValue());
        }
    }
}