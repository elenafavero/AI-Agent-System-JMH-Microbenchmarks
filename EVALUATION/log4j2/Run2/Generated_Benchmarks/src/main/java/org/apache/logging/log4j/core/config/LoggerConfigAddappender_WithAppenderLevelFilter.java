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
public class LoggerConfigAddappender_WithAppenderLevelFilter {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100"})
        public int appenderCount;

        public String loggerName;
        public org.apache.logging.log4j.Level appenderLevel;
        public org.apache.logging.log4j.core.Filter appenderFilter;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public java.util.List<org.apache.logging.log4j.core.Appender> appenders;
        public org.apache.logging.log4j.core.config.LoggerConfig loggerConfig;
        public int nextAppenderIndex;

        @Setup(org.openjdk.jmh.annotations.Level.Trial)
        public void setup() {
            loggerName = "benchmark.logger";
            appenderLevel = org.apache.logging.log4j.Level.INFO;
            appenderFilter = org.apache.logging.log4j.core.filter.ThresholdFilter.createFilter(
                    org.apache.logging.log4j.Level.WARN,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withPattern("%d %p %c %m%n")
                    .build();
            appenders = new java.util.ArrayList<org.apache.logging.log4j.core.Appender>(appenderCount);
            for (int i = 0; i < appenderCount; i++) {
                org.apache.logging.log4j.core.appender.AbstractAppender appender =
                        new org.apache.logging.log4j.core.appender.AbstractAppender("BenchmarkAppender" + i, null, layout, false, Property.EMPTY_ARRAY) {
                            @Override
                            public void append(final org.apache.logging.log4j.core.LogEvent event) {
                            }
                        };
                appender.start();
                appenders.add(appender);
            }
            nextAppenderIndex = 0;
        }

        @Setup(org.openjdk.jmh.annotations.Level.Invocation)
        public void setupInvocation() {
            loggerConfig = new org.apache.logging.log4j.core.config.LoggerConfig(
                    loggerName,
                    org.apache.logging.log4j.Level.DEBUG,
                    true);
            if (nextAppenderIndex >= appenders.size()) {
                nextAppenderIndex = 0;
            }
        }
    }

    @Benchmark
    public void addAppender(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.Appender appender = state.appenders.get(state.nextAppenderIndex);
        state.nextAppenderIndex++;
        blackhole.consume(state.loggerConfig);
        blackhole.consume(appender);
        blackhole.consume(state.appenderLevel);
        blackhole.consume(state.appenderFilter);
        state.loggerConfig.addAppender(appender, state.appenderLevel, state.appenderFilter);
        blackhole.consume(state.loggerConfig.getAppenders());
        blackhole.consume(state.loggerConfig);
    }
}