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
public class LoggerConfigRemoveappender_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int appenderCount;

        public String loggerName;
        public String targetAppenderName;
        public org.apache.logging.log4j.core.Appender[] appenders;
        public org.apache.logging.log4j.core.Filter filter;
        public org.apache.logging.log4j.Level appenderLevel;
        public org.apache.logging.log4j.core.config.LoggerConfig loggerConfig;

        @Setup(Level.Trial)
        public void setupTrial() {
            this.loggerName = "benchmark.logger";
            this.targetAppenderName = "benchmark-appender-target";
            this.appenderLevel = org.apache.logging.log4j.Level.INFO;
            this.filter = org.apache.logging.log4j.core.filter.ThresholdFilter.createFilter(
                    org.apache.logging.log4j.Level.WARN,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);
            this.appenders = new org.apache.logging.log4j.core.Appender[this.appenderCount];
            for (int i = 0; i < this.appenderCount - 1; i++) {
                this.appenders[i] = org.apache.logging.log4j.core.appender.NullAppender.createAppender(
                        "benchmark-appender-" + this.appenderCount + "-" + i);
            }
            this.appenders[this.appenderCount - 1] =
                    org.apache.logging.log4j.core.appender.NullAppender.createAppender(this.targetAppenderName);
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            this.loggerConfig = new org.apache.logging.log4j.core.config.LoggerConfig(
                    this.loggerName + "." + this.appenderCount,
                    org.apache.logging.log4j.Level.DEBUG,
                    true);
            for (int i = 0; i < this.appenders.length; i++) {
                org.apache.logging.log4j.core.Appender appender = this.appenders[i];
                this.loggerConfig.addAppender(appender, this.appenderLevel, this.filter);
            }
        }
    }

    @Benchmark
    public void removeAppender(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.config.LoggerConfig loggerConfig = state.loggerConfig;
        String targetName = state.targetAppenderName;
        blackhole.consume(loggerConfig);
        blackhole.consume(targetName);
        loggerConfig.removeAppender(targetName);
        blackhole.consume(loggerConfig.getAppenders());
    }
}