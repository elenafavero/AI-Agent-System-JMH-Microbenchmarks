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

        @Param({"10", "100"})
        public int loggerCount;

        @Param({"2", "5"})
        public int hierarchyDepth;

        public org.apache.logging.log4j.core.config.DefaultConfiguration configuration;
        public java.lang.String existingLoggerName;
        public java.lang.String descendantLoggerName;
        public java.lang.String missingLoggerName;

        @Setup(Level.Trial)
        public void setup() {
            configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();

            for (int i = 0; i < loggerCount; i++) {
                java.lang.String loggerName = buildLoggerName(i, hierarchyDepth);
                org.apache.logging.log4j.core.config.LoggerConfig loggerConfig =
                        org.apache.logging.log4j.core.config.LoggerConfig.createLogger(
                                false,
                                org.apache.logging.log4j.Level.INFO,
                                loggerName,
                                "true",
                                new org.apache.logging.log4j.core.config.AppenderRef[0],
                                null,
                                configuration,
                                null);
                configuration.addLogger(loggerName, loggerConfig);
            }

            existingLoggerName = buildLoggerName(loggerCount / 2, hierarchyDepth);
            descendantLoggerName = existingLoggerName + ".child.leaf";
            missingLoggerName = buildMissingLoggerName(loggerCount, hierarchyDepth);
        }

        private java.lang.String buildLoggerName(int index, int depth) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            builder.append("benchmark");
            for (int i = 0; i < depth; i++) {
                builder.append('.').append("segment").append(index).append('_').append(i);
            }
            return builder.toString();
        }

        private java.lang.String buildMissingLoggerName(int index, int depth) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            builder.append("missing");
            for (int i = 0; i < depth; i++) {
                builder.append('.').append("path").append(index).append('_').append(i);
            }
            builder.append('.').append("leaf");
            return builder.toString();
        }
    }

    @Benchmark
    public void getLoggerConfigExactMatch(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String loggerName = state.existingLoggerName;
        blackhole.consume(loggerName);
        org.apache.logging.log4j.core.config.LoggerConfig loggerConfig = state.configuration.getLoggerConfig(loggerName);
        blackhole.consume(loggerConfig);
    }

    @Benchmark
    public void getLoggerConfigAncestorMatch(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String loggerName = state.descendantLoggerName;
        blackhole.consume(loggerName);
        org.apache.logging.log4j.core.config.LoggerConfig loggerConfig = state.configuration.getLoggerConfig(loggerName);
        blackhole.consume(loggerConfig);
    }

    @Benchmark
    public void getLoggerConfigRootFallback(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String loggerName = state.missingLoggerName;
        blackhole.consume(loggerName);
        org.apache.logging.log4j.core.config.LoggerConfig loggerConfig = state.configuration.getLoggerConfig(loggerName);
        blackhole.consume(loggerConfig);
    }
}