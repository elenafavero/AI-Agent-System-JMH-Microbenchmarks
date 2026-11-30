package org.apache.logging.log4j.core.config;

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
public class AbstractConfigurationGetloggerconfig_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "128"})
        public int loggerCount;

        @Param({"4", "16"})
        public int depth;

        public org.apache.logging.log4j.core.config.AbstractConfiguration configuration;
        public String loggerName;

        @Setup(Level.Trial)
        public void setup() {
            configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
            for (int i = 0; i < loggerCount; i++) {
                String configuredName = buildConfiguredLoggerName(i, depth);
                org.apache.logging.log4j.core.config.LoggerConfig loggerConfig =
                        new org.apache.logging.log4j.core.config.LoggerConfig(
                                configuredName,
                                org.apache.logging.log4j.Level.INFO,
                                true);
                configuration.addLogger(configuredName, loggerConfig);
            }
            loggerName = buildLookupLoggerName(loggerCount / 2, depth);
        }

        private String buildConfiguredLoggerName(int index, int levels) {
            StringBuilder builder = new StringBuilder();
            builder.append("benchmark");
            builder.append('.');
            builder.append("logger");
            builder.append(index);
            for (int i = 0; i < levels; i++) {
                builder.append('.');
                builder.append("node");
                builder.append(i);
            }
            return builder.toString();
        }

        private String buildLookupLoggerName(int index, int levels) {
            StringBuilder builder = new StringBuilder();
            builder.append("benchmark");
            builder.append('.');
            builder.append("logger");
            builder.append(index);
            for (int i = 0; i < levels; i++) {
                builder.append('.');
                builder.append("node");
                builder.append(i);
            }
            builder.append('.');
            builder.append("leaf");
            return builder.toString();
        }
    }

    @Benchmark
    public void getLoggerConfig(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        String loggerNameValue = state.loggerName;
        blackhole.consume(loggerNameValue);
        org.apache.logging.log4j.core.config.LoggerConfig result = state.configuration.getLoggerConfig(loggerNameValue);
        blackhole.consume(result);
    }
}