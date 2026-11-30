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
import org.openjdk.jmh.infra.Blackhole;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class AbstractConfigurationSetup_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"4", "16", "64"})
        public int appenderCount;

        public int loggerCount;

        @Setup(Level.Iteration)
        public void setup() {
            loggerCount = appenderCount;
        }
    }

    @State(Scope.Thread)
    public static class InvocationState {
        public org.apache.logging.log4j.core.config.AbstractConfiguration configuration;

        @Setup(Level.Invocation)
        public void setup(BenchmarkState benchmarkState, Blackhole blackhole) {
            org.apache.logging.log4j.core.config.DefaultConfiguration createdConfiguration =
                    new org.apache.logging.log4j.core.config.DefaultConfiguration();
            blackhole.consume(createdConfiguration);

            for (int i = 0; i < benchmarkState.appenderCount; i++) {
                String appenderName = "ConsoleAppender" + i;
                blackhole.consume(appenderName);

                org.apache.logging.log4j.core.layout.PatternLayout layout =
                        org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                                .withPattern(org.apache.logging.log4j.core.config.DefaultConfiguration.DEFAULT_PATTERN)
                                .withConfiguration(createdConfiguration)
                                .build();
                blackhole.consume(layout);

                org.apache.logging.log4j.core.appender.ConsoleAppender appender =
                        org.apache.logging.log4j.core.appender.ConsoleAppender.newBuilder()
                                .setName(appenderName)
                                .setTarget(org.apache.logging.log4j.core.appender.ConsoleAppender.Target.SYSTEM_OUT)
                                .setLayout(layout)
                                .setConfiguration(createdConfiguration)
                                .build();
                blackhole.consume(appender);

                appender.start();
                createdConfiguration.addAppender(appender);

                String loggerName = "logger." + i;
                blackhole.consume(loggerName);

                org.apache.logging.log4j.core.config.LoggerConfig loggerConfig =
                        org.apache.logging.log4j.core.config.LoggerConfig.newBuilder()
                                .withLoggerName(loggerName)
                                .withLevel(org.apache.logging.log4j.Level.INFO)
                                .withConfig(createdConfiguration)
                                .build();
                blackhole.consume(loggerConfig);

                loggerConfig.addAppender(appender, org.apache.logging.log4j.Level.INFO, null);
                createdConfiguration.addLogger(loggerName, loggerConfig);
            }

            blackhole.consume(createdConfiguration.getAppenders());
            blackhole.consume(createdConfiguration.getLoggers());
            blackhole.consume(createdConfiguration.getRootLogger());
            blackhole.consume(createdConfiguration.getName());
            blackhole.consume(benchmarkState.loggerCount);

            configuration = createdConfiguration;
        }
    }

    @Benchmark
    public void setup(BenchmarkState benchmarkState, InvocationState invocationState, Blackhole blackhole) {
        blackhole.consume(benchmarkState.loggerCount);
        org.apache.logging.log4j.core.config.AbstractConfiguration configuration = invocationState.configuration;
        blackhole.consume(configuration);
        configuration.setup();
        blackhole.consume(configuration.getAppenders());
        blackhole.consume(configuration.getLoggers());
        blackhole.consume(configuration.getRootLogger());
        blackhole.consume(configuration.getName());
    }
}