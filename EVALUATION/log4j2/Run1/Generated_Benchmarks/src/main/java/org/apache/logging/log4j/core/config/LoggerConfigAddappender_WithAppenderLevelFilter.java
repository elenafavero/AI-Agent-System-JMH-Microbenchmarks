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

        public org.apache.logging.log4j.core.Filter filter;
        public org.apache.logging.log4j.Level appenderLevel;
        public String loggerNamePrefix;
        public org.apache.logging.log4j.core.Appender[] appenders;
        public LoggerConfig loggerConfig;

        @Setup(org.openjdk.jmh.annotations.Level.Trial)
        public void setup() {
            this.loggerNamePrefix = "benchmark.logger.";
            this.appenderLevel = org.apache.logging.log4j.Level.INFO;
            this.filter = org.apache.logging.log4j.core.filter.ThresholdFilter.createFilter(
                    org.apache.logging.log4j.Level.WARN,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            this.appenders = new org.apache.logging.log4j.core.Appender[appenderCount + 1];
            for (int i = 0; i < this.appenders.length; i++) {
                this.appenders[i] = org.apache.logging.log4j.core.appender.NullAppender.createAppender(
                        "benchmark-appender-" + appenderCount + "-" + i);
            }
        }

        @Setup(org.openjdk.jmh.annotations.Level.Invocation)
        public void setupInvocation() {
            this.loggerConfig = new LoggerConfig(
                    this.loggerNamePrefix + this.appenderCount,
                    org.apache.logging.log4j.Level.DEBUG,
                    true);
            for (int i = 0; i < this.appenderCount; i++) {
                this.loggerConfig.addAppender(this.appenders[i], this.appenderLevel, this.filter);
            }
        }
    }

    @Benchmark
    public void addAppender(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        LoggerConfig loggerConfig = state.loggerConfig;
        blackhole.consume(loggerConfig);

        org.apache.logging.log4j.core.Appender appender = state.appenders[state.appenderCount];
        blackhole.consume(appender);

        org.apache.logging.log4j.Level level = state.appenderLevel;
        blackhole.consume(level);

        org.apache.logging.log4j.core.Filter filter = state.filter;
        blackhole.consume(filter);

        loggerConfig.addAppender(appender, level, filter);

        java.util.Map<String, org.apache.logging.log4j.core.Appender> appenders = loggerConfig.getAppenders();
        blackhole.consume(appenders);
        blackhole.consume(appenders.size());
    }
}