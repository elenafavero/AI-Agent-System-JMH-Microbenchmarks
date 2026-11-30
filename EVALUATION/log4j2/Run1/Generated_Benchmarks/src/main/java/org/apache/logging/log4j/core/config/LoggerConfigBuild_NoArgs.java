package org.apache.logging.log4j.core.config;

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
public class LoggerConfigBuild_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "64"})
        public int loggerIndex;

        @Param({"8", "32"})
        public int propertyCount;

        public java.lang.String loggerName;
        public org.apache.logging.log4j.Level level;
        public boolean additive;
        public java.lang.String includeLocation;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.config.Property[] properties;
        public org.apache.logging.log4j.core.config.LoggerConfig.Builder<?> builder;

        @Setup
        public void setup() {
            this.loggerName = "benchmark.logger." + loggerIndex;
            this.level = (loggerIndex & 1) == 0 ? org.apache.logging.log4j.Level.INFO : org.apache.logging.log4j.Level.DEBUG;
            this.additive = (loggerIndex & 1) == 0;
            this.includeLocation = (propertyCount & 1) == 0 ? "true" : "false";
            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.properties = new org.apache.logging.log4j.core.config.Property[propertyCount];
            for (int i = 0; i < propertyCount; i++) {
                this.properties[i] = org.apache.logging.log4j.core.config.Property.createProperty(
                        "key" + i,
                        "value" + (loggerIndex + i));
            }

            org.apache.logging.log4j.core.config.LoggerConfig.Builder<?> localBuilder =
                    org.apache.logging.log4j.core.config.LoggerConfig.newBuilder();
            localBuilder.withLoggerName(this.loggerName);
            localBuilder.withLevel(this.level);
            localBuilder.withAdditivity(this.additive);
            localBuilder.withIncludeLocation(this.includeLocation);
            localBuilder.withConfig(this.configuration);
            localBuilder.withProperties(this.properties);
            this.builder = localBuilder;
        }
    }

    @Benchmark
    public void build(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.loggerName);
        blackhole.consume(state.level);
        blackhole.consume(state.additive);
        blackhole.consume(state.includeLocation);
        blackhole.consume(state.configuration);
        blackhole.consume(state.properties);

        org.apache.logging.log4j.core.config.LoggerConfig.Builder<?> builder = state.builder;
        blackhole.consume(builder);

        org.apache.logging.log4j.core.config.LoggerConfig result = builder.build();
        blackhole.consume(result);
    }
}