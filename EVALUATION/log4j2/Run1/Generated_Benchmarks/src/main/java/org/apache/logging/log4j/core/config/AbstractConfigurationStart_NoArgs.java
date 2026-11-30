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
public class AbstractConfigurationStart_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100", "1000"})
        public int loggerCount;

        @Param({
                "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n",
                "%level %logger %msg%n"
        })
        public String pattern;

        @Param({"INFO", "DEBUG"})
        public String levelName;

        @Param({"false", "true"})
        public boolean additivity;

        public org.apache.logging.log4j.Level level;
        public java.util.List<String> loggerNames;
        public java.util.List<String> appenderNames;
        public java.util.List<java.io.ByteArrayOutputStream> outputStreams;
        public org.apache.logging.log4j.core.LoggerContext loggerContext;
        public org.apache.logging.log4j.core.config.DefaultConfiguration configuration;

        @Setup(Level.Trial)
        public void setupTrial() {
            level = org.apache.logging.log4j.Level.valueOf(levelName);
            loggerNames = new java.util.ArrayList<String>(loggerCount);
            appenderNames = new java.util.ArrayList<String>(loggerCount);
            for (int i = 0; i < loggerCount; i++) {
                loggerNames.add("benchmark.logger." + i);
                appenderNames.add("benchmark.appender." + i);
            }
            loggerContext = new org.apache.logging.log4j.core.LoggerContext("benchmark");
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            outputStreams = new java.util.ArrayList<java.io.ByteArrayOutputStream>(loggerCount);
            configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
            configuration.setName("benchmark-" + loggerCount + '-' + levelName + '-' + additivity + '-' + pattern.hashCode());

            org.apache.logging.log4j.core.layout.PatternLayout layout =
                    org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                            .withPattern(pattern)
                            .withConfiguration(configuration)
                            .build();

            java.util.List<org.apache.logging.log4j.core.Appender> builtAppenders =
                    new java.util.ArrayList<org.apache.logging.log4j.core.Appender>(loggerCount);

            for (int i = 0; i < loggerCount; i++) {
                java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
                outputStreams.add(outputStream);

                org.apache.logging.log4j.core.appender.OutputStreamAppender appender =
                        org.apache.logging.log4j.core.appender.OutputStreamAppender.newBuilder()
                                .setName(appenderNames.get(i))
                                .setTarget(outputStream)
                                .setLayout(layout)
                                .setConfiguration(configuration)
                                .build();
                configuration.addAppender(appender);
                builtAppenders.add(appender);

                org.apache.logging.log4j.core.config.LoggerConfig loggerConfig =
                        org.apache.logging.log4j.core.config.LoggerConfig.newBuilder()
                                .withLoggerName(loggerNames.get(i))
                                .withLevel(level)
                                .withAdditivity(additivity)
                                .withConfig(configuration)
                                .build();
                loggerConfig.addAppender(appender, level, null);
                configuration.addLogger(loggerNames.get(i), loggerConfig);
            }

            org.apache.logging.log4j.core.config.LoggerConfig rootLogger = configuration.getRootLogger();
            if (!builtAppenders.isEmpty()) {
                rootLogger.addAppender(builtAppenders.get(0), level, null);
            }
        }
    }

    @Benchmark
    public void benchmarkStart(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.config.DefaultConfiguration configuration = state.configuration;

        blackhole.consume(configuration);
        blackhole.consume(state.loggerContext);
        blackhole.consume(state.level);
        blackhole.consume(state.loggerNames);
        blackhole.consume(state.appenderNames);
        blackhole.consume(state.outputStreams);
        blackhole.consume(configuration.getState());
        blackhole.consume(configuration.getName());
        blackhole.consume(configuration.getRootLogger());
        blackhole.consume(configuration.getAppenders());
        blackhole.consume(configuration.getLoggers());

        configuration.start();

        blackhole.consume(configuration.getState());
        blackhole.consume(configuration.isStarted());
        blackhole.consume(configuration.getRootLogger());
        blackhole.consume(configuration.getAppenders());
        blackhole.consume(configuration.getLoggers());

        for (java.io.ByteArrayOutputStream outputStream : state.outputStreams) {
            blackhole.consume(outputStream);
            blackhole.consume(outputStream.size());
        }
    }
}