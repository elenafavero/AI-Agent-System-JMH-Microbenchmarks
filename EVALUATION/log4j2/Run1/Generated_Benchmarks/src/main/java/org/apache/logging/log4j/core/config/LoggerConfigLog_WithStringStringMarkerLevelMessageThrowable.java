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
public class LoggerConfigLog_WithStringStringMarkerLevelMessageThrowable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "128"})
        public int messageSize;

        public LoggerConfig loggerConfig;
        public String loggerName;
        public String fqcn;
        public org.apache.logging.log4j.Marker marker;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.message.Message message;
        public Throwable throwable;
        public String baseText;
        public org.apache.logging.log4j.core.Appender appender;

        @Setup
        public void setup() {
            this.loggerName = "benchmark.logger";
            this.fqcn = "org.apache.logging.log4j.core.config.LoggerConfigLog_WithStringStringMarkerLevelMessageThrowable";
            this.marker = org.apache.logging.log4j.MarkerManager.getMarker("BENCHMARK_MARKER");
            this.level = org.apache.logging.log4j.Level.INFO;
            this.baseText = createText(messageSize);
            this.message = new org.apache.logging.log4j.message.SimpleMessage(this.baseText);
            this.throwable = new IllegalStateException(this.baseText + "-throwable");
            this.loggerConfig = new LoggerConfig(this.loggerName, this.level, true);
            this.appender = org.apache.logging.log4j.core.appender.NullAppender.createAppender("benchmark-null-appender");
            this.appender.start();
            this.loggerConfig.addAppender(this.appender, this.level, null);
        }

        private String createText(int size) {
            StringBuilder builder = new StringBuilder(size);
            while (builder.length() < size) {
                builder.append("benchmarkPayload");
            }
            return builder.substring(0, size);
        }
    }

    @Benchmark
    public void log(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.loggerConfig);
        blackhole.consume(state.loggerName);
        blackhole.consume(state.fqcn);
        blackhole.consume(state.marker);
        blackhole.consume(state.level);
        blackhole.consume(state.message);
        blackhole.consume(state.throwable);
        state.loggerConfig.log(
                state.loggerName,
                state.fqcn,
                state.marker,
                state.level,
                state.message,
                state.throwable);
    }
}