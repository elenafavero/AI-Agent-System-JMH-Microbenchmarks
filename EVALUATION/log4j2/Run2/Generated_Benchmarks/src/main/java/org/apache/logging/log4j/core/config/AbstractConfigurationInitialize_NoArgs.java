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
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.infra.Blackhole;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class AbstractConfigurationInitialize_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "10", "100"})
        public int packageCount;

        public java.util.List<java.lang.String> packageNames;
        public org.apache.logging.log4j.core.LoggerContext loggerContext;
        public BenchmarkConfiguration[] configurations;
        public int index;

        @Setup(org.openjdk.jmh.annotations.Level.Trial)
        public void setupTrial() {
            packageNames = new java.util.ArrayList<>();
            for (int i = 0; i < packageCount; i++) {
                packageNames.add("org.apache.logging.log4j.core.lookup");
            }
            loggerContext = new org.apache.logging.log4j.core.LoggerContext("benchmark-" + packageCount);
            configurations = new BenchmarkConfiguration[256];
            for (int i = 0; i < configurations.length; i++) {
                configurations[i] = new BenchmarkConfiguration(
                        loggerContext,
                        org.apache.logging.log4j.core.config.ConfigurationSource.NULL_SOURCE,
                        packageNames,
                        "benchmark-" + packageCount + '-' + i);
            }
            index = 0;
        }
    }

    @Benchmark
    public void initialize(BenchmarkState state, Blackhole blackhole) {
        BenchmarkConfiguration configuration = state.configurations[state.index];
        state.index++;
        if (state.index >= state.configurations.length) {
            state.index = 0;
        }

        blackhole.consume(configuration);
        blackhole.consume(configuration.getPluginPackages());
        blackhole.consume(configuration.getName());
        blackhole.consume(configuration.getLoggerContext());

        configuration.initialize();

        blackhole.consume(configuration.getState());
        blackhole.consume(configuration.getRootLogger());
        blackhole.consume(configuration.getWatchManager());
        blackhole.consume(configuration.getPluginPackages());
        blackhole.consume(configuration.getLoggerContext());
        blackhole.consume(configuration.getName());
    }

    static class BenchmarkConfiguration extends org.apache.logging.log4j.core.config.AbstractConfiguration {

        BenchmarkConfiguration(
                org.apache.logging.log4j.core.LoggerContext loggerContext,
                org.apache.logging.log4j.core.config.ConfigurationSource configurationSource,
                java.util.List<java.lang.String> packageNames,
                java.lang.String configurationName) {
            super(loggerContext, configurationSource);
            getPluginPackages().addAll(packageNames);
            setName(configurationName);
        }

        @Override
        protected void doConfigure() {
        }
    }
}