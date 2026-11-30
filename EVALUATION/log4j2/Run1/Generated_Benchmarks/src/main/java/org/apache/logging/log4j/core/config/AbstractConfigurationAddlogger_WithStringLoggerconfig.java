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
public class AbstractConfigurationAddlogger_WithStringLoggerconfig {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int loggerNameLength;

        @Param({"1", "8"})
        public int hierarchyDepth;

        @Param({"10", "100"})
        public int existingLoggerCount;

        public org.apache.logging.log4j.core.config.DefaultConfiguration[] configurations;
        public java.lang.String[] loggerNames;
        public org.apache.logging.log4j.core.config.LoggerConfig[] loggerConfigs;
        public int[] expectedLoggerCounts;
        public int index;

        @Setup(org.openjdk.jmh.annotations.Level.Iteration)
        public void setup() {
            int poolSize = 256;
            configurations = new org.apache.logging.log4j.core.config.DefaultConfiguration[poolSize];
            loggerNames = new java.lang.String[poolSize];
            loggerConfigs = new org.apache.logging.log4j.core.config.LoggerConfig[poolSize];
            expectedLoggerCounts = new int[poolSize];
            index = 0;

            for (int i = 0; i < poolSize; i++) {
                org.apache.logging.log4j.core.config.DefaultConfiguration configuration =
                        new org.apache.logging.log4j.core.config.DefaultConfiguration();

                for (int j = 0; j < existingLoggerCount; j++) {
                    java.lang.String existingLoggerName = buildLoggerName(loggerNameLength, hierarchyDepth, i, j);
                    org.apache.logging.log4j.core.config.LoggerConfig existingLoggerConfig =
                            org.apache.logging.log4j.core.config.LoggerConfig.createLogger(
                                    false,
                                    org.apache.logging.log4j.Level.INFO,
                                    existingLoggerName,
                                    "true",
                                    new org.apache.logging.log4j.core.config.AppenderRef[0],
                                    null,
                                    configuration,
                                    null);
                    configuration.addLogger(existingLoggerName, existingLoggerConfig);
                }

                java.lang.String loggerName = buildLoggerName(loggerNameLength, hierarchyDepth, i, existingLoggerCount + 1);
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

                configurations[i] = configuration;
                loggerNames[i] = loggerName;
                loggerConfigs[i] = loggerConfig;
                expectedLoggerCounts[i] = configuration.getLoggers().size() + 1;
            }
        }

        private java.lang.String buildLoggerName(int targetLength, int depth, int poolIndex, int uniqueIndex) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            builder.append("bench");
            builder.append(poolIndex);
            builder.append('_');
            builder.append(uniqueIndex);
            int segmentIndex = 0;
            while (builder.length() < targetLength) {
                builder.append('.');
                builder.append("segment");
                builder.append(depth);
                builder.append('_');
                builder.append(poolIndex);
                builder.append('_');
                builder.append(uniqueIndex);
                builder.append('_');
                builder.append(segmentIndex++);
            }
            for (int i = 1; i < depth; i++) {
                builder.append('.');
                builder.append("child");
                builder.append(i);
                builder.append('_');
                builder.append(poolIndex);
                builder.append('_');
                builder.append(uniqueIndex);
            }
            return builder.toString();
        }

        public int nextIndex() {
            int current = index;
            index++;
            if (index == configurations.length) {
                index = 0;
            }
            return current;
        }
    }

    @Benchmark
    public void addLogger(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int current = state.nextIndex();
        org.apache.logging.log4j.core.config.DefaultConfiguration configuration = state.configurations[current];
        java.lang.String loggerName = state.loggerNames[current];
        org.apache.logging.log4j.core.config.LoggerConfig loggerConfig = state.loggerConfigs[current];
        int expectedLoggerCount = state.expectedLoggerCounts[current];

        blackhole.consume(configuration);
        blackhole.consume(loggerName);
        blackhole.consume(loggerConfig);
        blackhole.consume(expectedLoggerCount);

        configuration.addLogger(loggerName, loggerConfig);

        org.apache.logging.log4j.core.config.LoggerConfig addedLoggerConfig =
                configuration.getLoggers().get(loggerName);
        int loggerCountAfterAdd = configuration.getLoggers().size();

        blackhole.consume(addedLoggerConfig);
        blackhole.consume(loggerCountAfterAdd);
        blackhole.consume(loggerCountAfterAdd == expectedLoggerCount);
        blackhole.consume(addedLoggerConfig == loggerConfig);
    }
}