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
public class PropertiesLookupEvaluate_WithLogeventString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "256"})
        public int propertyCount;

        public org.apache.logging.log4j.core.lookup.PropertiesLookup lookup;
        public org.apache.logging.log4j.core.LogEvent event;
        public String key;

        @Setup(Level.Trial)
        public void setup() {
            java.util.Map<String, String> contextProperties = new java.util.HashMap<String, String>();
            for (int i = 0; i < propertyCount; i++) {
                contextProperties.put("contextKey" + i, "contextValue" + i);
            }

            org.apache.logging.log4j.core.config.Property[] configProperties =
                    new org.apache.logging.log4j.core.config.Property[propertyCount];
            for (int i = 0; i < propertyCount; i++) {
                configProperties[i] = org.apache.logging.log4j.core.config.Property.createProperty(
                        "configKey" + i,
                        "configValue" + i);
            }

            lookup = new org.apache.logging.log4j.core.lookup.PropertiesLookup(configProperties, contextProperties);
            event = new org.apache.logging.log4j.core.impl.Log4jLogEvent.Builder()
                    .setLoggerName("benchmarkLogger")
                    .setLoggerFqcn("benchmarkFqcn")
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage("benchmarkMessage"))
                    .build();
            key = "configKey" + (propertyCount / 2);
        }
    }

    @Benchmark
    public void evaluate(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.event);
        blackhole.consume(state.key);
        org.apache.logging.log4j.core.lookup.LookupResult result = state.lookup.evaluate(state.event, state.key);
        blackhole.consume(result);
        if (result != null) {
            blackhole.consume(result.value());
            blackhole.consume(result.isLookupEvaluationAllowedInValue());
        }
    }
}